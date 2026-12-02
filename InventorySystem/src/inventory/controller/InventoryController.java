package inventory.controller;

import inventory.algorithms.Analytics;
import inventory.algorithms.Searching;
import inventory.algorithms.Sorting;
import inventory.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;

/**
 * The "C" in MVC. Views never touch the model directly: they ask the controller,
 * which validates input, calls the algorithms, updates the model and tells every
 * view to refresh. Invalid input is reported with IllegalArgumentException carrying
 * a user-friendly message that the view can show as-is.
 */
public class InventoryController {

    public enum SearchMode {
        NAME_LINEAR("Name  (Linear Search)"), ID_BINARY("Product ID  (Binary Search)");
        private final String label;
        SearchMode(String l) { label = l; }
        @Override public String toString() { return label; }
    }

    public enum SortMode {
        DEFAULT("Default order"),
        PRICE_LOW("Price: low to high  (Bubble Sort)"),
        PRICE_HIGH("Price: high to low  (Bubble Sort)"),
        STOCK_LOW("Stock: low to high  (Selection Sort)"),
        STOCK_HIGH("Stock: high to low  (Selection Sort)"),
        SALES_TOP("Best sellers first  (Merge Sort)");
        private final String label;
        SortMode(String l) { label = l; }
        @Override public String toString() { return label; }
    }

    private final InventoryModel model;
    private Consumer<String> alertHandler = s -> {};
    private String searchInfo = "Showing all products";
    private String sortInfo = "";

    public InventoryController(InventoryModel model) { this.model = model; }

    public void addChangeListener(Runnable r) { model.addListener(r); }
    public void setAlertHandler(Consumer<String> h) { alertHandler = h; }

    // ------------------------------------------------------------------ queries
    public List<Product> getProducts() { return model.getProducts(); }
    public Product getProduct(String id) { return model.getProduct(id); }          // HashMap lookup (Algorithm 10)
    public List<SaleRecord> getSales() { return model.getSales(); }
    public List<RestockRequest> getQueue() { return model.getQueueSnapshot(); }
    public List<RestockRequest> getCompleted() { return model.getCompleted(); }
    public List<Product> lowStock() { return Analytics.findLowStock(model.getProducts()); }
    public int forecast(Product p) { return Analytics.forecastNextMonth(p); }
    public int suggestedQty(Product p) { return Analytics.suggestedReorderQty(p); }
    public List<Analytics.Performance> analyse() { return Analytics.analyse(model.getProducts()); }
    public Map<String, Double> revenueByCategory() { return Analytics.revenueByCategory(model.getProducts()); }

    public Set<String> getCategories() {
        Set<String> cats = new TreeSet<>();
        for (Product p : model.getProducts()) cats.add(p.getCategory());
        return cats;
    }

    public double totalRevenue() {
        double t = 0;
        for (SaleRecord s : model.getSales()) t += s.getTotal();
        return t;
    }

    public String getAlgorithmInfo() {
        return sortInfo.isEmpty() ? searchInfo : searchInfo + "   |   " + sortInfo;
    }

    // ------------------------------------------------------------------ search & sort
    public List<Product> search(String query, SearchMode mode) {
        List<Product> all = model.getProducts();
        if (query == null || query.trim().isEmpty()) {
            searchInfo = "Showing all products";
            return new ArrayList<>(all);
        }
        String q = query.trim();
        if (mode == SearchMode.NAME_LINEAR) {
            List<Product> r = Searching.linearSearchByName(all, q);
            searchInfo = "Linear Search: " + Searching.comparisons + " comparisons, " + r.size() + " match(es)";
            return r;
        }
        // Binary search: accept "P007", "p7" or just "7"
        String id = q.toUpperCase();
        if (id.matches("P?\\d+")) id = String.format("P%03d", Integer.parseInt(id.replace("P", "")));
        Product p = Searching.binarySearchById(all, id);
        searchInfo = "Binary Search: " + Searching.comparisons + " comparisons, " + (p == null ? "not found" : "found " + p.getId());
        List<Product> r = new ArrayList<>();
        if (p != null) r.add(p);
        return r;
    }

    public List<Product> sort(List<Product> in, SortMode mode) {
        List<Product> out;
        switch (mode) {
            case PRICE_LOW:   out = Sorting.bubbleSortByPrice(in, true);  sortInfo = "Bubble Sort: "; break;
            case PRICE_HIGH:  out = Sorting.bubbleSortByPrice(in, false); sortInfo = "Bubble Sort: "; break;
            case STOCK_LOW:   out = Sorting.selectionSortByStock(in, true);  sortInfo = "Selection Sort: "; break;
            case STOCK_HIGH:  out = Sorting.selectionSortByStock(in, false); sortInfo = "Selection Sort: "; break;
            case SALES_TOP:   out = Sorting.mergeSortBySales(in); sortInfo = "Merge Sort: "; break;
            default:          sortInfo = ""; return new ArrayList<>(in);
        }
        sortInfo += Sorting.comparisons + " comparisons";
        return out;
    }

    // ------------------------------------------------------------------ product CRUD
    public Product addProduct(String name, String category, String price, String stock, String min) {
        Product tmp = parse(null, name, category, price, stock, min);
        model.addProduct(tmp);
        model.fireChange();
        alertIfLow(tmp);
        return tmp;
    }

    public void updateProduct(String id, String name, String category, String price, String stock, String min) {
        Product p = require(id);
        Product v = parse(id, name, category, price, stock, min);   // validates
        p.setName(v.getName()); p.setCategory(v.getCategory()); p.setPrice(v.getPrice());
        p.setStock(v.getStock()); p.setMinStock(v.getMinStock());
        model.fireChange();
        alertIfLow(p);
    }

    public void deleteProduct(String id) {
        require(id);
        model.removeProduct(id);
        model.fireChange();
    }

    private Product parse(String id, String name, String category, String price, String stock, String min) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) throw new IllegalArgumentException("Product name is required.");
        String cat = category == null || category.trim().isEmpty() ? "General" : category.trim();
        double pr = parseDouble(price, "Price");
        int st = parseInt(stock, "Stock quantity");
        int mn = parseInt(min, "Minimum stock level");
        if (pr <= 0) throw new IllegalArgumentException("Price must be greater than zero.");
        if (st < 0 || mn < 0) throw new IllegalArgumentException("Stock values cannot be negative.");
        return new Product(id == null ? model.nextProductId() : id, n, cat, pr, st, mn, 0, new int[6]);
    }

    private double parseDouble(String t, String label) {
        try { return Double.parseDouble(t.trim().replace(",", "")); }
        catch (Exception e) { throw new IllegalArgumentException(label + " must be a valid number."); }
    }

    private int parseInt(String t, String label) {
        try { return Integer.parseInt(t.trim()); }
        catch (Exception e) { throw new IllegalArgumentException(label + " must be a whole number."); }
    }

    private Product require(String id) {
        Product p = model.getProduct(id);
        if (p == null) throw new IllegalArgumentException("Please select a product first.");
        return p;
    }

    // ------------------------------------------------------------------ sales
    public SaleRecord recordSale(String productId, int qty) {
        Product p = require(productId);
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");
        if (qty > p.getStock())
            throw new IllegalArgumentException("Only " + p.getStock() + " unit(s) of " + p.getName() + " in stock.");
        p.sell(qty);
        SaleRecord s = new SaleRecord(model.nextSaleId(), p.getId(), p.getName(), qty, qty * p.getPrice(),
                java.time.LocalDateTime.now());
        model.addSale(s);
        model.fireChange();
        alertIfLow(p);
        return s;
    }

    private void alertIfLow(Product p) {
        if (p.getStatus() == Product.Status.OUT)
            alertHandler.accept(p.getName() + " is OUT OF STOCK. Queue a restock request.");
        else if (p.getStatus() == Product.Status.LOW)
            alertHandler.accept("Low stock: " + p.getName() + " has " + p.getStock() + " left (minimum " + p.getMinStock() + ").");
    }

    // ------------------------------------------------------------------ restocking (FIFO queue)
    public RestockRequest requestRestock(String productId) {
        Product p = require(productId);
        if (model.hasPendingRequest(productId))
            throw new IllegalArgumentException(p.getName() + " already has a pending restock request.");
        RestockRequest r = new RestockRequest(model.nextRequestId(), p.getId(), p.getName(), Analytics.suggestedReorderQty(p));
        model.enqueue(r);
        model.fireChange();
        return r;
    }

    public int queueAllLowStock() {
        int added = 0;
        for (Product p : lowStock()) {
            if (!model.hasPendingRequest(p.getId())) {
                model.enqueue(new RestockRequest(model.nextRequestId(), p.getId(), p.getName(), Analytics.suggestedReorderQty(p)));
                added++;
            }
        }
        model.fireChange();
        return added;
    }

    /** Algorithm 7 - FIFO queue processing: the oldest request is always served first. */
    public RestockRequest processNextRestock() {
        RestockRequest r = model.dequeue();
        if (r == null) throw new IllegalArgumentException("The restock queue is empty.");
        Product p = model.getProduct(r.getProductId());
        if (p != null) p.restock(r.getQuantity());
        r.markProcessed();
        model.addCompleted(r);
        model.fireChange();
        return r;
    }

    public int processAllRestocks() {
        int n = 0;
        while (!model.getQueueSnapshot().isEmpty()) { processNextRestock(); n++; }
        return n;
    }

    // ------------------------------------------------------------------ reports
    public String generateSummary() {
        List<Product> all = model.getProducts();
        List<Analytics.Performance> perf = analyse();
        StringBuilder sb = new StringBuilder();
        sb.append("INVENTORY SUMMARY REPORT - ").append(LocalDate.now()).append("\n");
        sb.append("--------------------------------------------\n");
        sb.append("Products tracked : ").append(all.size()).append("\n");
        sb.append("Total revenue    : Rs. ").append(String.format("%,.2f", totalRevenue())).append(" (recorded sales)\n");
        sb.append("Low / out of stock: ").append(lowStock().size()).append("\n\n");
        sb.append("TOP 3 PRODUCTS (Merge Sort + Sales Analysis)\n");
        for (int i = 0; i < Math.min(3, perf.size()); i++)
            sb.append("  ").append(i + 1).append(". ").append(perf.get(i).product.getName())
              .append(" - ").append(perf.get(i).product.getUnitsSold()).append(" units\n");
        sb.append("\nNEEDS RESTOCKING (Low Stock Detection)\n");
        for (Product p : lowStock())
            sb.append("  ").append(p.getName()).append(": ").append(p.getStock()).append(" in stock, forecast ")
              .append(forecast(p)).append("/month, suggest ordering ").append(suggestedQty(p)).append("\n");
        return sb.toString();
    }

    public void exportReport(File f) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(f))) {
            w.println("Rank,Product ID,Product,Category,Units Sold,Revenue,Share %,Stock,Min Stock,Status,Forecast Next Month,Suggested Reorder");
            for (Analytics.Performance r : analyse()) {
                Product p = r.product;
                w.println(r.rank + "," + p.getId() + ",\"" + p.getName().replace("\"", "\"\"") + "\"," + p.getCategory() + ","
                        + p.getUnitsSold() + "," + String.format("%.2f", r.revenue) + "," + String.format("%.1f", r.sharePercent) + ","
                        + p.getStock() + "," + p.getMinStock() + "," + p.getStatus().getLabel() + ","
                        + forecast(p) + "," + suggestedQty(p));
            }
        }
    }
}
