package queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Random;

import org.junit.jupiter.api.Test;

import model.Priority;
import model.ReplenishmentRequest;

class RequestHeapTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);

    private static ReplenishmentRequest request(String store, int stock, Priority priority) {
        ReplenishmentRequest r = new ReplenishmentRequest(store, "P001", 50, stock, 10.0,
                priority, NOW, NOW.plusHours(24));
        r.updateScore(NOW);
        return r;
    }

    @Test
    void pollReturnsRequestsInDescendingScoreOrder() {
        RequestHeap heap = new RequestHeap();
        Random rnd = new Random(1);
        for (int i = 0; i < 1000; i++) {
            heap.insert(request("S" + i, rnd.nextInt(100), Priority.values()[rnd.nextInt(4)]));
        }
        double previous = Double.MAX_VALUE;
        int count = 0;
        while (!heap.isEmpty()) {
            double score = heap.poll().getScore();
            assertTrue(score <= previous, "heap order violated");
            previous = score;
            count++;
        }
        assertEquals(1000, count);
    }

    @Test
    void emptyHeapReturnsNull() {
        RequestHeap heap = new RequestHeap();
        assertNull(heap.poll());
        assertNull(heap.peek());
    }

    @Test
    void cancelRemovesRequestAndKeepsOrder() {
        RequestHeap heap = new RequestHeap();
        ReplenishmentRequest a = request("S001", 0, Priority.NORMAL);    // most urgent
        ReplenishmentRequest b = request("S002", 50, Priority.NORMAL);   // least urgent
        ReplenishmentRequest c = request("S003", 10, Priority.NORMAL);
        heap.insert(a);
        heap.insert(b);
        heap.insert(c);

        assertSame(a, heap.remove(a.getRequestId()));
        assertFalse(heap.contains(a.getRequestId()));
        assertNull(heap.remove(a.getRequestId()));                       // cancelling twice
        assertSame(c, heap.poll());
        assertSame(b, heap.poll());
    }

    @Test
    void escalatingPriorityMovesRequestToTheTop() {
        RequestHeap heap = new RequestHeap();
        ReplenishmentRequest b = request("S002", 50, Priority.NORMAL);   // score 29.9
        ReplenishmentRequest c = request("S003", 10, Priority.NORMAL);   // score 46.6
        heap.insert(b);
        heap.insert(c);
        assertSame(c, heap.peek());

        assertTrue(heap.updatePriority(b.getRequestId(), Priority.CRITICAL, NOW));   // b becomes 49.9
        assertSame(b, heap.peek());
    }
}