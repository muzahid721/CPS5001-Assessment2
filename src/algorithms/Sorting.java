package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;


public final class Sorting {

    private Sorting() {
        // utility class
    }



    public static <T> void mergeSort(List<T> list, Comparator<? super T> cmp) {
        if (list.size() < 2) {
            return;
        }
        List<T> buffer = new ArrayList<>(list);
        mergeSort(list, buffer, 0, list.size() - 1, cmp);
    }

    private static <T> void mergeSort(List<T> list, List<T> buffer, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) >>> 1;
        mergeSort(list, buffer, lo, mid, cmp);
        mergeSort(list, buffer, mid + 1, hi, cmp);
        merge(list, buffer, lo, mid, hi, cmp);
    }

    private static <T> void merge(List<T> list, List<T> buffer, int lo, int mid, int hi, Comparator<? super T> cmp) {
        for (int k = lo; k <= hi; k++) {
            buffer.set(k, list.get(k));
        }
        int i = lo;
        int j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                list.set(k, buffer.get(j++));
            } else if (j > hi) {
                list.set(k, buffer.get(i++));
            } else if (cmp.compare(buffer.get(j), buffer.get(i)) < 0) {
                list.set(k, buffer.get(j++));
            } else {
                list.set(k, buffer.get(i++));
            }
        }
    }
    

    private static final Random RANDOM = new Random(42);

    public static <T> void quickSort(List<T> list, Comparator<? super T> cmp) {
        quickSort(list, 0, list.size() - 1, cmp);
    }

    private static <T> void quickSort(List<T> list, int lo, int hi, Comparator<? super T> cmp) {
        while (lo < hi) {
            swap(list, lo, lo + RANDOM.nextInt(hi - lo + 1));
            T pivot = list.get(lo);


            int lt = lo;
            int i = lo + 1;
            int gt = hi;
            while (i <= gt) {
                int c = cmp.compare(list.get(i), pivot);
                if (c < 0) {
                    swap(list, lt++, i++);
                } else if (c > 0) {
                    swap(list, i, gt--);
                } else {
                    i++;
                }
            }


            if (lt - lo < hi - gt) {
                quickSort(list, lo, lt - 1, cmp);
                lo = gt + 1;
            } else {
                quickSort(list, gt + 1, hi, cmp);
                hi = lt - 1;
            }
        }
    }

    private static <T> void swap(List<T> list, int a, int b) {
        T tmp = list.get(a);
        list.set(a, list.get(b));
        list.set(b, tmp);
    }
}