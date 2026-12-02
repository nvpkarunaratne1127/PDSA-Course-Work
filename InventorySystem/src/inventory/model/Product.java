package inventory.model;

/** A single product record (the "M" in MVC holds all business data). */
public class Product {

    public enum Status {
        HEALTHY("In Stock"), LOW("Low Stock"), OUT("Out of Stock");
        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
        @Override public String toString() { return label; }
    }

    private final String id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private int minStock;
    private int unitsSold;
    /** Units sold in each of the last 6 months (last element = current month). */
    private final int[] demandHistory;

    public Product(String id, String name, String category, double price,
                   int stock, int minStock, int unitsSold, int[] demandHistory) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.minStock = minStock;
        this.unitsSold = unitsSold;
        this.demandHistory = demandHistory.clone();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getMinStock() { return minStock; }
    public int getUnitsSold() { return unitsSold; }
    public double getRevenue() { return unitsSold * price; }
    public int[] getDemandHistory() { return demandHistory.clone(); }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public Status getStatus() {
        if (stock <= 0) return Status.OUT;
        if (stock < minStock) return Status.LOW;
        return Status.HEALTHY;
    }

    public void sell(int qty) {
        stock -= qty;
        unitsSold += qty;
        demandHistory[demandHistory.length - 1] += qty;
    }

    public void restock(int qty) { stock += qty; }

    @Override public String toString() { return id + " - " + name; }
}
