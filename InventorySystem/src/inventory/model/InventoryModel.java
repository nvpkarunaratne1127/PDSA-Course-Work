package inventory.model;

import java.util.*;

/**
 * The application's data store. It deliberately uses the four data structures
 * required by the brief, each for the job it is best at:
 *
 *   HashMap    - O(1) product lookup by ID
 *   ArrayList  - ordered inventory records for display, searching and sorting
 *   LinkedList - sales history (O(1) insertion at the head = newest first)
 *   Queue      - FIFO restocking requests (backed by LinkedList)
 *
 * Views observe the model through simple change listeners (Observer pattern).
 */
public class InventoryModel {

    private final Map<String, Product> productMap = new HashMap<>();
    private final List<Product> products = new ArrayList<>();
    private final LinkedList<SaleRecord> sales = new LinkedList<>();
    private final Queue<RestockRequest> restockQueue = new LinkedList<>();
    private final List<RestockRequest> completedRestocks = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    private int productSeq = 0, saleSeq = 0, requestSeq = 0;

    // ---------- ID generation (sequential, so the ArrayList stays sorted by ID) ----------
    public String nextProductId() { return String.format("P%03d", ++productSeq); }
    public String nextSaleId()    { return String.format("S%04d", ++saleSeq); }
    public String nextRequestId() { return String.format("R%03d", ++requestSeq); }

    // ---------- Products ----------
    public void addProduct(Product p) {
        productMap.put(p.getId(), p);
        products.add(p);
    }

    public void removeProduct(String id) {
        Product p = productMap.remove(id);
        if (p != null) products.remove(p);
        restockQueue.removeIf(r -> r.getProductId().equals(id));
    }

    /** HashMap lookup - O(1). */
    public Product getProduct(String id) { return productMap.get(id); }

    public List<Product> getProducts() { return Collections.unmodifiableList(products); }

    // ---------- Sales (linked list) ----------
    public void addSale(SaleRecord s) { sales.addFirst(s); }
    public List<SaleRecord> getSales() { return Collections.unmodifiableList(sales); }

    // ---------- Restock queue (FIFO) ----------
    public void enqueue(RestockRequest r) { restockQueue.offer(r); }
    public RestockRequest dequeue() { return restockQueue.poll(); }
    public List<RestockRequest> getQueueSnapshot() { return new ArrayList<>(restockQueue); }
    public boolean hasPendingRequest(String productId) {
        for (RestockRequest r : restockQueue) if (r.getProductId().equals(productId)) return true;
        return false;
    }
    public void addCompleted(RestockRequest r) { completedRestocks.add(r); }
    public List<RestockRequest> getCompleted() { return Collections.unmodifiableList(completedRestocks); }

    // ---------- Observer ----------
    public void addListener(Runnable r) { listeners.add(r); }
    public void fireChange() { for (Runnable r : new ArrayList<>(listeners)) r.run(); }
}
