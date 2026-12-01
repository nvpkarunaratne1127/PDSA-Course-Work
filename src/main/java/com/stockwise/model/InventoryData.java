package com.stockwise.model;

import java.io.Serializable;
import java.util.*;

public class InventoryData implements Serializable {
    private static final long serialVersionUID = 1L;
    private final HashMap<String, Product> products = new HashMap<>();
    private final ArrayList<String> displayOrder = new ArrayList<>();
    private final LinkedList<SaleTransaction> sales = new LinkedList<>();
    private final Queue<RestockRequest> restockQueue = new ArrayDeque<>();

    public HashMap<String,Product> getProducts(){return products;}
    public ArrayList<String> getDisplayOrder(){return displayOrder;}
    public LinkedList<SaleTransaction> getSales(){return sales;}
    public Queue<RestockRequest> getRestockQueue(){return restockQueue;}
}
