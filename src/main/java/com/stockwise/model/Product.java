package com.stockwise.model;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private String name, category, supplier;
    private int quantity, minimumStock, totalSold;
    private double unitPrice;

    public Product(String id, String name, String category, String supplier,
                   int quantity, int minimumStock, double unitPrice) {
        this.id=id; this.name=name; this.category=category; this.supplier=supplier;
        this.quantity=quantity; this.minimumStock=minimumStock; this.unitPrice=unitPrice;
    }
    public String getId(){return id;} public String getName(){return name;}
    public String getCategory(){return category;} public String getSupplier(){return supplier;}
    public int getQuantity(){return quantity;} public int getMinimumStock(){return minimumStock;}
    public double getUnitPrice(){return unitPrice;} public int getTotalSold(){return totalSold;}
    public void setName(String v){name=v;} public void setCategory(String v){category=v;}
    public void setSupplier(String v){supplier=v;} public void setQuantity(int v){quantity=v;}
    public void setMinimumStock(int v){minimumStock=v;} public void setUnitPrice(double v){unitPrice=v;}
    public void addSold(int amount){totalSold += amount;}
    public double getStockValue(){return quantity*unitPrice;}
    public boolean isLowStock(){return quantity<=minimumStock;}
}
