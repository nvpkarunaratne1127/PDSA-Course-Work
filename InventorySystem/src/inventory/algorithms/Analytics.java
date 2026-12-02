package inventory.algorithms;

import inventory.model.Product;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

/** Business-intelligence algorithms: low-stock detection, forecasting and sales analysis. */
public final class Analytics {
    private Analytics() {}

    /** Algorithm 6 - Low Stock Detection: single O(n) pass, flags stock below the minimum level. */
    public static List<Product> findLowStock(List<Product> list) {
        List<Product> low = new ArrayList<>();
        for (Product p : list) if (p.getStock() < p.getMinStock() || p.getStock() <= 0) low.add(p);
        return low;
    }

    /** Algorithm 8 - Moving Average: mean of the latest `window` months of demand. */
    public static double movingAverage(int[] history, int window) {
        int w = Math.min(window, history.length);
        double sum = 0;
        for (int i = history.length - w; i < history.length; i++) sum += history[i];
        return sum / w;
    }

    /** Forecast of next month's demand (3-month moving average, rounded up). */
    public static int forecastNextMonth(Product p) {
        return (int) Math.ceil(movingAverage(p.getDemandHistory(), 3));
    }

    /**
     * Suggested reorder quantity: bring stock up to the larger of
     * (2 x minimum level) or (forecast demand + safety buffer of one minimum level).
     */
    public static int suggestedReorderQty(Product p) {
        int target = Math.max(p.getMinStock() * 2, forecastNextMonth(p) + p.getMinStock());
        return Math.max(target - p.getStock(), p.getMinStock());
    }

    /** One row of the Algorithm 9 (Sales Analysis) output. */
    public static final class Performance {
        public final int rank;
        public final Product product;
        public final double revenue;
        public final double sharePercent;
        Performance(int rank, Product product, double revenue, double share) {
            this.rank = rank; this.product = product; this.revenue = revenue; this.sharePercent = share;
        }
    }

    /** Algorithm 9 - Sales Analysis: revenue, share of total and rank (via merge sort by units sold). */
    public static List<Performance> analyse(List<Product> products) {
        double total = 0;
        for (Product p : products) total += p.getRevenue();
        List<Product> ranked = Sorting.mergeSortBySales(products);
        List<Performance> out = new ArrayList<>();
        int rank = 1;
        for (Product p : ranked) {
            out.add(new Performance(rank++, p, p.getRevenue(), total == 0 ? 0 : p.getRevenue() * 100.0 / total));
        }
        return out;
    }

    public static Map<String, Double> revenueByCategory(List<Product> products) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Product p : products) map.merge(p.getCategory(), p.getRevenue(), Double::sum);
        return map;
    }

    /** Total units sold per month across all products (last 6 months). */
    public static int[] monthlyDemand(List<Product> products) {
        int[] totals = new int[6];
        for (Product p : products) {
            int[] h = p.getDemandHistory();
            for (int i = 0; i < 6; i++) totals[i] += h[i];
        }
        return totals;
    }

    public static String[] lastMonthLabels(int n) {
        String[] labels = new String[n];
        LocalDate d = LocalDate.now();
        for (int i = 0; i < n; i++) {
            labels[n - 1 - i] = d.minusMonths(i).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        return labels;
    }
}
