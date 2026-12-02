package inventory.model;

import java.time.LocalDateTime;

/** A stock replenishment request waiting in the FIFO queue. */
public class RestockRequest {
    private final String requestId, productId, productName;
    private final int quantity;
    private final LocalDateTime requestedAt;
    private LocalDateTime processedAt;

    public RestockRequest(String requestId, String productId, String productName, int quantity) {
        this.requestId = requestId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.requestedAt = LocalDateTime.now();
    }

    public String getRequestId() { return requestId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void markProcessed() { processedAt = LocalDateTime.now(); }
}
