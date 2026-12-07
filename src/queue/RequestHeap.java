package queue;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Priority;
import model.ReplenishmentRequest;


public class RequestHeap {
    private final List<ReplenishmentRequest> heap = new ArrayList<>();
    private final Map<String, Integer> indexOf = new HashMap<>();


    public void insert(ReplenishmentRequest r) {
        heap.add(r);
        indexOf.put(r.getRequestId(), heap.size() - 1);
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
        indexOf.remove(top.getRequestId());
        if (!heap.isEmpty()) {
            heap.set(0, last);
            indexOf.put(last.getRequestId(), 0);
            siftDown(0);
        }
        return top;
    }


    public boolean contains(String requestId) {
        return indexOf.containsKey(requestId);
    }


    public ReplenishmentRequest remove(String requestId) {
        Integer i = indexOf.get(requestId);
        if (i == null) {
            return null;
        }
        ReplenishmentRequest target = heap.get(i);
        ReplenishmentRequest last = heap.remove(heap.size() - 1);
        indexOf.remove(requestId);
        if (i < heap.size()) {
            heap.set(i, last);
            indexOf.put(last.getRequestId(), i);
            siftUp(i);
            siftDown(indexOf.get(last.getRequestId()));
        }
        return target;
    }


    public boolean updatePriority(String requestId, Priority newPriority, LocalDateTime now) {
        Integer i = indexOf.get(requestId);
        if (i == null) {
            return false;
        }
        ReplenishmentRequest r = heap.get(i);
        double oldScore = r.getScore();
        r.setPriority(newPriority);
        r.updateScore(now);
        if (r.getScore() > oldScore) {
            siftUp(i);
        } else {
            siftDown(i);
        }
        return true;
    }


    public void refreshAll(LocalDateTime now) {
        for (ReplenishmentRequest r : heap) {
            r.updateScore(now);
        }
        for (int i = heap.size() / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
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
        indexOf.put(heap.get(a).getRequestId(), a);
        indexOf.put(heap.get(b).getRequestId(), b);
    }
}