package inventory.algorithms;

import inventory.model.Product;
import java.util.*;

/** Searching algorithms. Each run records how many comparisons it made. */
public final class Searching {
    private Searching() {}

    /** Number of comparisons made by the most recent search (shown in the UI). */
    public static int comparisons;

    /**
     * Algorithm 1 - Linear Search by name. O(n).
     * Checks every product, so it supports partial / case-insensitive matches.
     */
    public static List<Product> linearSearchByName(List<Product> list, String query) {
        comparisons = 0;
        List<Product> matches = new ArrayList<>();
        String q = query.toLowerCase();
        for (Product p : list) {
            comparisons++;
            if (p.getName().toLowerCase().contains(q)) matches.add(p);
        }
        return matches;
    }

    /**
     * Algorithm 2 - Binary Search by product ID. O(log n).
     * PRECONDITION: the list is sorted by ID (the model guarantees this because
     * IDs are generated sequentially and appended).
     */
    public static Product binarySearchById(List<Product> sortedById, String id) {
        comparisons = 0;
        int lo = 0, hi = sortedById.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            comparisons++;
            int cmp = sortedById.get(mid).getId().compareTo(id);
            if (cmp == 0) return sortedById.get(mid);
            if (cmp < 0) lo = mid + 1; else hi = mid - 1;
        }
        return null;
    }
}
