package com.stockwise.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RestockRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String productId, productName;
    private final int requestedQuantity;
    private final LocalDateTime createdAt;
    public RestockRequest(String id, String name, int qty) {
        productId=id; productName=name; requestedQuantity=qty; createdAt=LocalDateTime.now();
    }
    public String getProductId(){return productId;} public String getProductName(){return productName;}
    public int getRequestedQuantity(){return requestedQuantity;} public LocalDateTime getCreatedAt(){return createdAt;}
}
