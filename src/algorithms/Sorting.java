package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Own implementations of merge sort and quick sort (instead of relying on Collections.sort). */
public final class Sorting {

    private Sorting() {
        // utility class
    }

    // ---------- Merge sort: O(n log n) always, stable, O(n) extra memory ----------

    public static <T> void mergeSort(List<T> list, Comparator<? super T> cmp) {
        if (list.size() < 2) {
            return;
        }
        List<T> buffer = new ArrayList<>(list);          // one helper list, reused by every merge
        mergeSort(list, buffer, 0, list.size() - 1, cmp);
    }

    private static <T> void mergeSort(List<T> list, List<T> buffer, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) {
            return;                                       // 0 or 1 element: already sorted
        }
        int mid = (lo + hi) >>> 1;                        // middle (>>> 1 avoids int overflow)
        mergeSort(list, buffer, lo, mid, cmp);            // sort left half
        mergeSort(list, buffer, mid + 1, hi, cmp);        // sort right half
        merge(list, buffer, lo, mid, hi, cmp);            // join the two sorted halves
    }

    private static <T> void merge(List<T> list, List<T> buffer, int lo, int mid, int hi, Comparator<? super T> cmp) {
        for (int k = lo; k <= hi; k++) {
            buffer.set(k, list.get(k));
        }
        int i = lo;          // next item of the left half
        int j = mid + 1;     // next item of the right half
        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                list.set(k, buffer.get(j++));             // left half used up
            } else if (j > hi) {
                list.set(k, buffer.get(i++));             // right half used up
            } else if (cmp.compare(buffer.get(j), buffer.get(i)) < 0) {
                list.set(k, buffer.get(j++));             // right is smaller
            } else {
                list.set(k, buffer.get(i++));             // left wins ties -> stable
            }
        }
    }
}