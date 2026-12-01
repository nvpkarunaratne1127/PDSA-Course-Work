package com.stockwise.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class SaleTransaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String productId, productName;
    private final int quantity;
    private final double unitPrice;
    private final LocalDateTime date;

    public SaleTransaction(String productId, String productName, int quantity, double unitPrice) {
        this.productId=productId; this.productName=productName; this.quantity=quantity;
        this.unitPrice=unitPrice; this.date=LocalDateTime.now();
    }
    public String getProductId(){return productId;} public String getProductName(){return productName;}
    public int getQuantity(){return quantity;} public double getUnitPrice(){return unitPrice;}
    public LocalDateTime getDate(){return date;} public double getRevenue(){return quantity*unitPrice;}
}
