package algorithms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class SortingTest {

    private static List<Integer> randomList(int n, int bound, long seed) {
        Random r = new Random(seed);
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(r.nextInt(bound));
        }
        return list;
    }

    private static List<List<Integer>> testCases() {
        List<Integer> sorted = randomList(5000, 100000, 1);
        Collections.sort(sorted);
        List<Integer> reversed = new ArrayList<>(sorted);
        Collections.reverse(reversed);
        return List.of(randomList(5000, 100000, 2), randomList(5000, 5, 3), sorted, reversed,
                new ArrayList<>(), new ArrayList<>(List.of(42)));
    }

    @Test
    void mergeSortMatchesJavaSort() {
        for (List<Integer> data : testCases()) {
            List<Integer> expected = new ArrayList<>(data);
            Collections.sort(expected);
            List<Integer> actual = new ArrayList<>(data);
            Sorting.mergeSort(actual, Comparator.naturalOrder());
            assertEquals(expected, actual);
        }
    }

    @Test
    void quickSortMatchesJavaSort() {
        for (List<Integer> data : testCases()) {
            List<Integer> expected = new ArrayList<>(data);
            Collections.sort(expected);
            List<Integer> actual = new ArrayList<>(data);
            Sorting.quickSort(actual, Comparator.naturalOrder());
            assertEquals(expected, actual);
        }
    }

    @Test
    void mergeSortIsStable() {
        // Each item is {key, original position}; sort by key only.
        List<int[]> items = new ArrayList<>();
        Random r = new Random(4);
        for (int i = 0; i < 1000; i++) {
            items.add(new int[]{r.nextInt(10), i});
        }
        Sorting.mergeSort(items, Comparator.comparingInt(item -> item[0]));
        for (int i = 1; i < items.size(); i++) {
            int[] before = items.get(i - 1);
            int[] after = items.get(i);
            assertTrue(before[0] <= after[0]);
            if (before[0] == after[0]) {
                assertTrue(before[1] < after[1], "equal keys must keep their original order");
            }
        }
    }
}