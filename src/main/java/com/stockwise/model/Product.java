package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A product record. Holds its own sales history (units sold per day). */
public class Product {
    private final String id;
    private String name;
    private double price;
    private int quantity;
    private final List<Integer> dailySales = new ArrayList<>();

    public Product(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public List<Integer> getDailySales() { return Collections.unmodifiableList(dailySales); }
    public void addDailySale(int units) { dailySales.add(units); }
}
