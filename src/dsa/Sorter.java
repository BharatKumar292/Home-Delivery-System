package dsa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Our own sorting algorithms (no Collections.sort / Arrays.sort).
 *   mergeSort - stable, always O(n log n), recursive divide and conquer
 *   quickSort - in place, O(n log n) on average, O(n^2) worst case
 * Used by ReportService to sort orders, food items and riders.
 */
public final class Sorter {

    private Sorter() { }

    // ---------------- merge sort ----------------

    public static <T> void mergeSort(T[] array, Comparator<? super T> cmp) {
        if (array.length < 2) return;
        T[] temp = array.clone();
        mergeSort(array, temp, 0, array.length - 1, cmp);
    }

    private static <T> void mergeSort(T[] a, T[] temp, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, temp, lo, mid, cmp);
        mergeSort(a, temp, mid + 1, hi, cmp);

        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            // <= keeps equal elements in their old order (stable sort)
            if (cmp.compare(a[i], a[j]) <= 0) temp[k++] = a[i++];
            else temp[k++] = a[j++];
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= hi) temp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = temp[k];
    }

    // ---------------- quick sort ----------------

    public static <T> void quickSort(T[] array, Comparator<? super T> cmp) {
        quickSort(array, 0, array.length - 1, cmp);
    }

    private static <T> void quickSort(T[] a, int lo, int hi, Comparator<? super T> cmp) {
        while (lo < hi) {
            int p = partition(a, lo, hi, cmp);
            // recurse into the smaller part, loop on the bigger one (stack stays O(log n))
            if (p - lo < hi - p) {
                quickSort(a, lo, p - 1, cmp);
                lo = p + 1;
            } else {
                quickSort(a, p + 1, hi, cmp);
                hi = p - 1;
            }
        }
    }

    private static <T> int partition(T[] a, int lo, int hi, Comparator<? super T> cmp) {
        // median-of-three pivot avoids the worst case on already sorted data
        int mid = (lo + hi) >>> 1;
        if (cmp.compare(a[mid], a[lo]) < 0) swap(a, mid, lo);
        if (cmp.compare(a[hi], a[lo]) < 0) swap(a, hi, lo);
        if (cmp.compare(a[hi], a[mid]) < 0) swap(a, hi, mid);
        swap(a, mid, hi);                       // pivot goes to the end
        T pivot = a[hi];

        int i = lo;
        for (int j = lo; j < hi; j++) {
            if (cmp.compare(a[j], pivot) < 0) swap(a, i++, j);
        }
        swap(a, i, hi);
        return i;
    }

    private static <T> void swap(T[] a, int i, int j) {
        T t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    // ---------------- helpers for Lists ----------------

    /** New list sorted with merge sort. The original list is not changed. */
    @SuppressWarnings("unchecked")
    public static <T> List<T> mergeSorted(List<T> list, Comparator<? super T> cmp) {
        T[] array = (T[]) list.toArray();
        mergeSort(array, cmp);
        return new ArrayList<>(Arrays.asList(array));
    }

    /** New list sorted with quick sort. The original list is not changed. */
    @SuppressWarnings("unchecked")
    public static <T> List<T> quickSorted(List<T> list, Comparator<? super T> cmp) {
        T[] array = (T[]) list.toArray();
        quickSort(array, cmp);
        return new ArrayList<>(Arrays.asList(array));
    }
}
