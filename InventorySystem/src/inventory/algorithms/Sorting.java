package inventory.algorithms;

import inventory.model.Product;
import java.util.*;

/** Hand-written sorting algorithms (no Collections.sort) that never modify the input list. */
public final class Sorting {
    private Sorting() {}

    public static int comparisons;

    /** Algorithm 3 - Bubble Sort by price. O(n^2), stops early if a pass makes no swaps. */
    public static List<Product> bubbleSortByPrice(List<Product> in, boolean ascending) {
        comparisons = 0;
        Product[] a = in.toArray(new Product[0]);
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                comparisons++;
                boolean outOfOrder = ascending ? a[j].getPrice() > a[j + 1].getPrice()
                                               : a[j].getPrice() < a[j + 1].getPrice();
                if (outOfOrder) { swap(a, j, j + 1); swapped = true; }
            }
            if (!swapped) break;
        }
        return new ArrayList<>(Arrays.asList(a));
    }

    /** Algorithm 4 - Selection Sort by stock quantity. O(n^2), at most n-1 swaps. */
    public static List<Product> selectionSortByStock(List<Product> in, boolean ascending) {
        comparisons = 0;
        Product[] a = in.toArray(new Product[0]);
        for (int i = 0; i < a.length - 1; i++) {
            int best = i;
            for (int j = i + 1; j < a.length; j++) {
                comparisons++;
                if (ascending ? a[j].getStock() < a[best].getStock()
                              : a[j].getStock() > a[best].getStock()) best = j;
            }
            if (best != i) swap(a, i, best);
        }
        return new ArrayList<>(Arrays.asList(a));
    }

    /** Algorithm 5 - Merge Sort by units sold (best sellers first). O(n log n), stable. */
    public static List<Product> mergeSortBySales(List<Product> in) {
        comparisons = 0;
        Product[] a = in.toArray(new Product[0]);
        mergeSort(a, new Product[a.length], 0, a.length - 1);
        return new ArrayList<>(Arrays.asList(a));
    }

    private static void mergeSort(Product[] a, Product[] tmp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid);
        mergeSort(a, tmp, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            comparisons++;
            if (a[i].getUnitsSold() >= a[j].getUnitsSold()) tmp[k++] = a[i++];
            else tmp[k++] = a[j++];
        }
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo + 1);
    }

    private static void swap(Product[] a, int i, int j) {
        Product t = a[i]; a[i] = a[j]; a[j] = t;
    }
}
