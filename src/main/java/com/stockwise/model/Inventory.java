package model;

import java.util.*;

/**
 * MODEL: all data and all algorithms live here. No GUI code.
 *
 * Data structures
 *   HashMap<String, Product>  products by unique ID        (O(1) average add/search/update/delete)
 *   ArrayList<Product>        ordered product records      (display, name search)
 *   Queue<StockRequest>       incoming stock requests      (FIFO)
 *
 * New functionalities
 *   1. lowStockAlert()   linear traversal of the HashMap, O(n)
 *   2. predictRestock()  average calculation + Merge Sort, O(n log n)
 */
public class Inventory {
    private final HashMap<String, Product> productMap = new HashMap<>();
    private final ArrayList<Product> productList = new ArrayList<>();
    private final Queue<StockRequest> requestQueue = new LinkedList<>();

    // ------------------------------------------------ existing functionalities
    public void addProduct(String id, String name, double price, int qty) {
        id = clean(id);
        if (id.isEmpty() || name.trim().isEmpty()) throw new IllegalArgumentException("ID and name are required.");
        if (price < 0 || qty < 0) throw new IllegalArgumentException("Price and quantity cannot be negative.");
        if (productMap.containsKey(id)) throw new IllegalArgumentException("Product ID " + id + " already exists.");
        Product p = new Product(id, name.trim(), price, qty);
        productMap.put(id, p);   // O(1)
        productList.add(p);
    }

    public void updateStock(String id, int newQty) {
        if (newQty < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        requireProduct(id).setQuantity(newQty);   // O(1) lookup
    }

    public Product searchById(String id) {
        return productMap.get(clean(id));   // O(1)
    }

    /** Linear search over the ArrayList, O(n). */
    public List<Product> searchByName(String keyword) {
        List<Product> results = new ArrayList<>();
        String k = keyword.trim().toLowerCase();
        for (Product p : productList)
            if (p.getName().toLowerCase().contains(k)) results.add(p);
        return results;
    }

    public void deleteProduct(String id) {
        Product p = requireProduct(id);
        productMap.remove(p.getId());   // O(1)
        productList.remove(p);          // O(n)
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(productList);
    }

    // --------------------------------------------------------- stock requests
    public void addStockRequest(String id, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        requireProduct(id);
        requestQueue.offer(new StockRequest(clean(id), amount));   // enqueue O(1)
    }

    /** Dequeues the oldest request and applies it. Returns a message describing what happened. */
    public String processNextRequest() {
        StockRequest r = requestQueue.poll();   // dequeue O(1)
        if (r == null) return "No pending requests.";
        Product p = productMap.get(r.getProductId());
        if (p == null) return "Product " + r.getProductId() + " no longer exists. Request dropped.";
        p.setQuantity(p.getQuantity() + r.getAmount());
        return "Added " + r.getAmount() + " units to " + p.getName() + " (stock now " + p.getQuantity() + ").";
    }

    public List<StockRequest> getPendingRequests() {
        return new ArrayList<>(requestQueue);
    }

    // ------------------------------------------------------------ sales record
    public void recordSale(String id, int unitsSold) {
        Product p = requireProduct(id);
        if (unitsSold < 0) throw new IllegalArgumentException("Units sold cannot be negative.");
        if (unitsSold > p.getQuantity()) throw new IllegalArgumentException("Only " + p.getQuantity() + " units in stock.");
        p.setQuantity(p.getQuantity() - unitsSold);
        p.addDailySale(unitsSold);
    }

    // ============================================== NEW FUNCTIONALITY 1
    /** Low Stock Alert: visit every product once, keep those below the threshold. O(n). */
    public List<Product> lowStockAlert(int threshold) {
        List<Product> low = new ArrayList<>();
        for (Product p : productMap.values())
            if (p.getQuantity() < threshold) low.add(p);
        return low;
    }

    // ============================================== NEW FUNCTIONALITY 2
    /**
     * Sales-Based Stock Prediction.
     *   avgDaily = sum(dailySales) / number of days
     *   daysLeft = current stock / avgDaily
     * Products that will run out within the supplier lead time are kept,
     * then ranked soonest-first with Merge Sort. O(n log n).
     */
    public List<Prediction> predictRestock(int leadTimeDays, int targetCoverDays) {
        if (leadTimeDays < 0 || targetCoverDays <= 0) throw new IllegalArgumentException("Enter valid day values.");
        List<Prediction> list = new ArrayList<>();
        for (Product p : productList) {
            List<Integer> sales = p.getDailySales();
            if (sales.isEmpty()) continue;
            int total = 0;
            for (int s : sales) total += s;
            double avg = (double) total / sales.size();
            if (avg == 0) continue;
            double daysLeft = p.getQuantity() / avg;
            if (daysLeft <= leadTimeDays) {
                int order = (int) Math.ceil(avg * targetCoverDays) - p.getQuantity();
                list.add(new Prediction(p, avg, daysLeft, Math.max(order, 0)));
            }
        }
        return mergeSort(list);
    }

    /** Merge Sort by daysLeft ascending: split, sort halves, merge. */
    private List<Prediction> mergeSort(List<Prediction> a) {
        if (a.size() <= 1) return a;
        int mid = a.size() / 2;
        List<Prediction> left = mergeSort(new ArrayList<>(a.subList(0, mid)));
        List<Prediction> right = mergeSort(new ArrayList<>(a.subList(mid, a.size())));
        return merge(left, right);
    }

    private List<Prediction> merge(List<Prediction> l, List<Prediction> r) {
        List<Prediction> out = new ArrayList<>();
        int i = 0, j = 0;
        while (i < l.size() && j < r.size())
            out.add(l.get(i).getDaysLeft() <= r.get(j).getDaysLeft() ? l.get(i++) : r.get(j++));
        while (i < l.size()) out.add(l.get(i++));
        while (j < r.size()) out.add(r.get(j++));
        return out;
    }

    // ----------------------------------------------------------------- helpers
    public void loadSampleData() {
        addProduct("P001", "Rice 1kg", 220, 40);
        addProduct("P002", "Milk Powder", 950, 12);
        addProduct("P003", "Paracetamol", 35, 150);
        addProduct("P004", "Sugar 1kg", 260, 8);
        addProduct("P005", "Soap", 120, 60);
        int[][] sales = {
            {6, 7, 5, 8, 6, 7, 9}, {2, 3, 2, 4, 3, 2, 3}, {10, 8, 12, 9, 11, 10, 9},
            {3, 2, 4, 3, 3, 4, 2}, {1, 2, 1, 0, 2, 1, 1}
        };
        for (int i = 0; i < sales.length; i++)
            for (int s : sales[i]) productList.get(i).addDailySale(s);
    }

    private Product requireProduct(String id) {
        Product p = productMap.get(clean(id));
        if (p == null) throw new IllegalArgumentException("Product " + clean(id) + " not found.");
        return p;
    }

    private String clean(String id) { return id == null ? "" : id.trim().toUpperCase(); }
}
