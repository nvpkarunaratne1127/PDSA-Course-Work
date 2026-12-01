package com.stockwise.service;

import com.stockwise.model.*;
import java.util.*;

public class AlgorithmService {
    private AlgorithmService() {}

    // 1. Linear search: O(n), useful for partial name/category matches.
    public static List<Product> linearSearch(Collection<Product> products, String query) {
        List<Product> result = new ArrayList<>();
        String q=query.toLowerCase();
        for(Product p: products) {
            if(p.getName().toLowerCase().contains(q) || p.getCategory().toLowerCase().contains(q)
                    || p.getId().toLowerCase().contains(q)) result.add(p);
        }
        return result;
    }

    // 2. Binary search: O(log n) after O(n log n) sorting of the copied list.
    public static Product binarySearchById(Collection<Product> products, String id) {
        List<Product> sorted=new ArrayList<>(products);
        mergeSort(sorted, Comparator.comparing(Product::getId, String.CASE_INSENSITIVE_ORDER));
        int low=0, high=sorted.size()-1;
        while(low<=high) {
            int mid=(low+high) >>> 1;
            int cmp=sorted.get(mid).getId().compareToIgnoreCase(id);
            if(cmp==0) return sorted.get(mid);
            if(cmp<0) low=mid+1; else high=mid-1;
        }
        return null;
    }

    // 3. Bubble sort: O(n^2), sort by unit price.
    public static List<Product> bubbleSortByPrice(Collection<Product> source) {
        List<Product> a=new ArrayList<>(source);
        for(int i=0;i<a.size()-1;i++) {
            boolean swapped=false;
            for(int j=0;j<a.size()-i-1;j++) {
                if(a.get(j).getUnitPrice()>a.get(j+1).getUnitPrice()) {
                    Product t=a.get(j); a.set(j,a.get(j+1)); a.set(j+1,t); swapped=true;
                }
            }
            if(!swapped) break;
        }
        return a;
    }

    // 4. Selection sort: O(n^2), sort by available quantity ascending.
    public static List<Product> selectionSortByQuantity(Collection<Product> source) {
        List<Product> a=new ArrayList<>(source);
        for(int i=0;i<a.size()-1;i++) {
            int min=i;
            for(int j=i+1;j<a.size();j++)
                if(a.get(j).getQuantity()<a.get(min).getQuantity()) min=j;
            Product t=a.get(i); a.set(i,a.get(min)); a.set(min,t);
        }
        return a;
    }

    // 5. Merge sort: O(n log n), generic comparator and stable merge.
    public static void mergeSort(List<Product> a, Comparator<Product> comparator) {
        if(a.size()<2) return;
        int mid=a.size()/2;
        List<Product> left=new ArrayList<>(a.subList(0,mid));
        List<Product> right=new ArrayList<>(a.subList(mid,a.size()));
        mergeSort(left,comparator); mergeSort(right,comparator);
        int i=0,j=0,k=0;
        while(i<left.size() && j<right.size())
            a.set(k++, comparator.compare(left.get(i),right.get(j))<=0 ? left.get(i++) : right.get(j++));
        while(i<left.size()) a.set(k++,left.get(i++));
        while(j<right.size()) a.set(k++,right.get(j++));
    }
    public static List<Product> mergeSortByUnitsSold(Collection<Product> source) {
        List<Product> a=new ArrayList<>(source);
        mergeSort(a,Comparator.comparingInt(Product::getTotalSold).reversed());
        return a;
    }

    // 6. Low-stock detection: O(n).
    public static List<Product> detectLowStock(Collection<Product> products) {
        List<Product> low=new ArrayList<>();
        for(Product p:products) if(p.isLowStock()) low.add(p);
        return low;
    }

    // 7. Sales analysis: O(s + p), aggregate transaction totals by product.
    public static Map<String, double[]> salesAnalysis(Collection<SaleTransaction> sales) {
        Map<String,double[]> result=new HashMap<>();
        for(SaleTransaction s:sales) {
            double[] totals=result.computeIfAbsent(s.getProductId(), k->new double[2]);
            totals[0]+=s.getQuantity(); totals[1]+=s.getRevenue();
        }
        return result;
    }

    // 8. Moving-average prediction: average quantity sold per transaction for a product.
    public static double predictAverageSale(Collection<SaleTransaction> sales, String productId) {
        int units=0, count=0;
        for(SaleTransaction s:sales) if(s.getProductId().equals(productId)) {
            units+=s.getQuantity(); count++;
        }
        return count==0 ? 0 : (double)units/count;
    }
}
