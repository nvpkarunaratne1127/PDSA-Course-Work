package com.stockwise.controller;

import com.stockwise.model.*;
import com.stockwise.service.AlgorithmService;
import com.stockwise.util.DataStore;
import java.util.*;

public class InventoryController {
    private final DataStore store;
    private final InventoryData data;
    public InventoryController(DataStore store){this.store=store;this.data=store.load();}
    private void persist(){store.save(data);}
    public List<Product> getProducts(){
        List<Product> list=new ArrayList<>();
        for(String id:data.getDisplayOrder()){Product p=data.getProducts().get(id);if(p!=null)list.add(p);}
        return list;
    }
    public Product getProduct(String id){return data.getProducts().get(id);}
    public void addProduct(Product p){
        if(data.getProducts().containsKey(p.getId())) throw new IllegalArgumentException("Product ID already exists.");
        data.getProducts().put(p.getId(),p);data.getDisplayOrder().add(p.getId());persist();
    }
    public void updateProduct(Product p){
        if(!data.getProducts().containsKey(p.getId())) throw new IllegalArgumentException("Product not found.");
        data.getProducts().put(p.getId(),p);persist();
    }
    public void deleteProduct(String id){
        if(!data.getProducts().containsKey(id)) throw new IllegalArgumentException("Product not found.");
        data.getProducts().remove(id);data.getDisplayOrder().remove(id);persist();
    }
    public List<Product> linearSearch(String q){return AlgorithmService.linearSearch(getProducts(),q);}
    public Product binarySearch(String id){return AlgorithmService.binarySearchById(getProducts(),id);}
    public List<Product> bubbleSort(){return AlgorithmService.bubbleSortByPrice(getProducts());}
    public List<Product> selectionSort(){return AlgorithmService.selectionSortByQuantity(getProducts());}
    public List<Product> mergeSort(){return AlgorithmService.mergeSortByUnitsSold(getProducts());}
    public List<Product> lowStock(){return AlgorithmService.detectLowStock(getProducts());}
    public List<SaleTransaction> getSales(){return new ArrayList<>(data.getSales());}
    public Queue<RestockRequest> getRestockQueue(){return new ArrayDeque<>(data.getRestockQueue());}
    public void recordSale(String id,int qty){
        Product p=getProduct(id);
        if(p==null)throw new IllegalArgumentException("Product ID not found.");
        if(qty<=0)throw new IllegalArgumentException("Quantity must be greater than zero.");
        if(qty>p.getQuantity())throw new IllegalArgumentException("Not enough stock available.");
        p.setQuantity(p.getQuantity()-qty);p.addSold(qty);
        data.getSales().addFirst(new SaleTransaction(id,p.getName(),qty,p.getUnitPrice()));
        if(p.isLowStock()) enqueueRestock(id,Math.max(p.getMinimumStock()*2-p.getQuantity(),p.getMinimumStock()));
        persist();
    }
    public void enqueueRestock(String id,int qty){
        Product p=getProduct(id);if(p==null)throw new IllegalArgumentException("Product ID not found.");
        if(qty<=0)throw new IllegalArgumentException("Restock quantity must be positive.");
        boolean exists=data.getRestockQueue().stream().anyMatch(r->r.getProductId().equals(id));
        if(!exists)data.getRestockQueue().offer(new RestockRequest(id,p.getName(),qty));
        persist();
    }
    public RestockRequest processNextRestock(){
        RestockRequest r=data.getRestockQueue().poll();
        if(r==null)throw new IllegalArgumentException("There are no pending restock requests.");
        Product p=getProduct(r.getProductId());
        if(p!=null)p.setQuantity(p.getQuantity()+r.getRequestedQuantity());
        persist();return r;
    }
    public Map<String,double[]> salesAnalysis(){return AlgorithmService.salesAnalysis(data.getSales());}
    public double predictDemand(String id){return AlgorithmService.predictAverageSale(data.getSales(),id);}
    public double totalStockValue(){return getProducts().stream().mapToDouble(Product::getStockValue).sum();}
    public double totalRevenue(){return data.getSales().stream().mapToDouble(SaleTransaction::getRevenue).sum();}
    public int totalUnitsSold(){return data.getSales().stream().mapToInt(SaleTransaction::getQuantity).sum();}
}
