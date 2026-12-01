package model;

/** A request to add stock to a product; waits in the queue until processed. */
public class StockRequest {
    private final String productId;
    private final int amount;

    public StockRequest(String productId, int amount) {
        this.productId = productId;
        this.amount = amount;
    }

    public String getProductId() { return productId; }
    public int getAmount() { return amount; }
}
