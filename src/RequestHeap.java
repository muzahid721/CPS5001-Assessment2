import java.util.ArrayList;
import java.util.List;


public class RequestHeap {
    private final List<ReplenishmentRequest> heap = new ArrayList<>();


    public void insert(ReplenishmentRequest r) {
        heap.add(r);
        siftUp(heap.size() - 1);
    }

    public ReplenishmentRequest peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }


    public ReplenishmentRequest poll() {
        if (heap.isEmpty()) {
            return null;
        }
        ReplenishmentRequest top = heap.get(0);
        ReplenishmentRequest last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return top;
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).getScore() <= heap.get(parent).getScore()) {
                break;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int largest = i;

            if (left < heap.size() && heap.get(left).getScore() > heap.get(largest).getScore()) {
                largest = left;
            }

            if (right < heap.size() && heap.get(right).getScore() > heap.get(largest).getScore()) {
                largest = right;
            }

            if (largest == i) {
                break;
            }
            swap(i, largest);
            i = largest;
        }
    }

    private void swap(int a, int b) {
        ReplenishmentRequest tmp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, tmp);
    }
}