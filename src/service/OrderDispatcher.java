package service;

import dsa.BinaryHeap;
import dsa.LinkedQueue;
import model.Order;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The two waiting lines for orders (pure memory, no database):
 *   - PriorityOrderQueue : a max-heap for express orders and aged orders
 *   - OrderQueue         : a FIFO linked queue for normal orders
 *
 * Dispatch policy: priority queue first, then the normal queue.
 *
 * Aging (prevents starvation):
 *   score = priority + minutes waiting / 5
 * A normal order waits in the FIFO queue, but when its score reaches the express
 * threshold (3) it is promoted into the heap. Scores change with time, so the heap
 * is rebuilt (heapify, O(n)) before an order is chosen.
 */
public class OrderDispatcher {

    public static final double MINUTES_PER_POINT = 5.0;

    private final BinaryHeap<Order> priorityQueue;
    private final LinkedQueue<Order> normalQueue = new LinkedQueue<>();

    public OrderDispatcher() {
        // highest score first; on a tie the older order first
        priorityQueue = new BinaryHeap<>((a, b) -> {
            LocalDateTime now = LocalDateTime.now();
            int byScore = Double.compare(score(b, now), score(a, now));
            if (byScore != 0) return byScore;
            return Integer.compare(a.getOrderId(), b.getOrderId());
        });
    }

    // ---------- scoring ----------

    public static double score(Order order, LocalDateTime now) {
        return order.getPriority() + minutesWaiting(order, now) / MINUTES_PER_POINT;
    }

    public static double minutesWaiting(Order order, LocalDateTime now) {
        if (order.getOrderDate() == null) return 0;
        long seconds = Duration.between(order.getOrderDate(), now).getSeconds();
        return Math.max(0, seconds) / 60.0;
    }

    // ---------- adding / removing ----------

    /** Express orders go to the heap, normal orders to the FIFO queue. */
    public void add(Order order) {
        if (order.isExpress()) priorityQueue.insert(order);
        else normalQueue.enqueue(order);
    }

    /** Removes a cancelled / rejected order from whichever line it is in. */
    public void remove(int orderId) {
        priorityQueue.removeIf(o -> o.getOrderId() == orderId);
        normalQueue.removeIf(o -> o.getOrderId() == orderId);
    }

    // ---------- choosing the next order ----------

    /**
     * Applies aging and returns the order that should be served next
     * (without removing it), or null when both lines are empty.
     */
    public Order peekNext() {
        applyAging();
        if (!priorityQueue.isEmpty()) return priorityQueue.peek();
        return normalQueue.peek();
    }

    /** Removes the order returned by peekNext(). Call it after the dispatch succeeded. */
    public Order pollNext() {
        applyAging();
        if (!priorityQueue.isEmpty()) return priorityQueue.poll();
        if (!normalQueue.isEmpty()) return normalQueue.dequeue();
        return null;
    }

    /** Moves normal orders that waited long enough into the heap, then re-heapifies. */
    public int applyAging() {
        LocalDateTime now = LocalDateTime.now();
        LinkedQueue<Order> aged = normalQueue.removeIf(
            o -> score(o, now) >= Order.EXPRESS_THRESHOLD);

        int moved = 0;
        for (Order o : aged) {
            priorityQueue.insert(o);
            moved++;
        }
        priorityQueue.rebuild();
        return moved;
    }

    // ---------- views for the admin screen ----------

    public int priorityCount() { return priorityQueue.size(); }

    public int normalCount() { return normalQueue.size(); }

    public boolean isEmpty() { return priorityQueue.isEmpty() && normalQueue.isEmpty(); }

    /** Heap contents, best first. */
    public List<Order> priorityOrders() {
        applyAging();
        return priorityQueue.toSortedList();
    }

    /** FIFO contents, oldest first. */
    public List<Order> normalOrders() {
        List<Order> list = new ArrayList<>();
        for (Order o : normalQueue) list.add(o);
        return list;
    }

    public void clear() {
        priorityQueue.removeIf(o -> true);
        normalQueue.removeIf(o -> true);
    }
}
