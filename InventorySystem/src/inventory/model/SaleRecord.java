package inventory.model;

import java.time.LocalDateTime;

/** One entry in the sales transaction history. */
public class SaleRecord {
    private final String saleId, productId, productName;
    private final int quantity;
    private final double total;
    private final LocalDateTime time;

    public SaleRecord(String saleId, String productId, String productName,
                      int quantity, double total, LocalDateTime time) {
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.total = total;
        this.time = time;
    }

    public String getSaleId() { return saleId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotal() { return total; }
    public LocalDateTime getTime() { return time; }
}
