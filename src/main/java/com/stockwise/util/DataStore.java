package com.stockwise.util;

import com.stockwise.model.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataStore {
    private final Path file=Paths.get("data","stockwise-data.ser");
    public InventoryData load() {
        try {
            if(Files.exists(file)) {
                try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(file))) {
                    return (InventoryData)in.readObject();
                }
            }
        } catch(Exception ex) { System.err.println("Could not load saved data: "+ex.getMessage()); }
        InventoryData data=createSampleData(); save(data); return data;
    }
    public void save(InventoryData data) {
        try {
            Files.createDirectories(file.getParent());
            try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(file))) { out.writeObject(data); }
        } catch(IOException ex) { throw new RuntimeException("Unable to save data: "+ex.getMessage(),ex); }
    }
    private InventoryData createSampleData() {
        InventoryData d=new InventoryData();
        add(d,new Product("P1001","Wireless Mouse","Electronics","Tech Suppliers",8,10,2500));
        add(d,new Product("P1002","Notebook A5","Stationery","City Distributors",75,20,180));
        add(d,new Product("P1003","USB-C Cable","Electronics","Tech Suppliers",14,12,950));
        add(d,new Product("P1004","Water Bottle","Lifestyle","Green Wholesale",6,15,1200));
        add(d,new Product("P1005","Ballpoint Pen","Stationery","City Distributors",120,30,90));
        add(d,new Product("P1006","Desk Lamp","Home & Office","Bright Traders",22,8,3200));
        d.getSales().add(new SaleTransaction("P1001","Wireless Mouse",3,2500));
        d.getSales().add(new SaleTransaction("P1002","Notebook A5",12,180));
        d.getSales().add(new SaleTransaction("P1003","USB-C Cable",5,950));
        d.getProducts().get("P1001").addSold(3);
        d.getProducts().get("P1002").addSold(12);
        d.getProducts().get("P1003").addSold(5);
        return d;
    }
    private void add(InventoryData d,Product p){d.getProducts().put(p.getId(),p);d.getDisplayOrder().add(p.getId());}
}
