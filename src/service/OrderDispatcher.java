package service;

import dsa.MaxHeap;
import dsa.LinkedQueue;
import model.Order;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDispatcher {

    public static final double MINUTES_PER_POINT = 5.0;
    private final MaxHeap<Order> priorityQueue;
    private final LinkedQueue<Order> normalQueue = new LinkedQueue<>();

    public OrderDispatcher() {
        // max-heap: the order with the HIGHER score is "bigger" and comes out first;
        // on a tie the older order (smaller id) is bigger
        priorityQueue = new MaxHeap<>((a, b) -> {
            LocalDateTime now = LocalDateTime.now();
            int byScore = Double.compare(score(a, now), score(b, now));
            if (byScore != 0) 
                return byScore;
            return Integer.compare(b.getOrderId(), a.getOrderId());
        });
    }

    // scoring

    public static double score(Order order, LocalDateTime now) {
        return order.getPriority() + minutesWaiting(order, now) / MINUTES_PER_POINT;
    }

    public static double minutesWaiting(Order order, LocalDateTime now) {
        if (order.getOrderDate() == null) 
            return 0;
        long seconds = Duration.between(order.getOrderDate(), now).getSeconds();
        return Math.max(0, seconds) / 60.0;
    }

    //  adding / removing 

    // Express orders go to the heap, normal orders to the FIFO queue. 
    public void add(Order order) {
        if (order.isExpress()) 
            priorityQueue.insert(order);
        else 
            normalQueue.enqueue(order);
    }

    // Removes a cancelled / rejected order from whichever line it is in. 
    public void remove(int orderId) {
        priorityQueue.removeIf(o -> o.getOrderId() == orderId);
        normalQueue.removeIf(o -> o.getOrderId() == orderId);
    }

    //  choosing the next order 
    public Order peekNext() {
        applyAging();
        if (!priorityQueue.isEmpty()) 
            return priorityQueue.peek();
        return normalQueue.peek();
    }

    // Removes the order returned by peekNext(). Call it after the dispatch succeeded. 
    public Order pollNext() {
        applyAging();
        if (!priorityQueue.isEmpty()) return priorityQueue.extractMax();
        if (!normalQueue.isEmpty()) return normalQueue.dequeue();
        return null;
    }

    // Moves normal orders that waited long enough into the heap, then re-heapifies. 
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

    //  views for the admin screen 

    public int priorityCount() { 
        return priorityQueue.size(); 
    }

    public int normalCount() { 
        return normalQueue.size(); 
    }

    public boolean isEmpty() { 
        return priorityQueue.isEmpty() && normalQueue.isEmpty(); 
    }

    // Heap contents, best first. 
    public List<Order> priorityOrders() {
        applyAging();
        return priorityQueue.toSortedList();
    }

    // FIFO contents, oldest first. 
    public List<Order> normalOrders() {
        List<Order> list = new ArrayList<>();
        for (Order o : normalQueue) 
            list.add(o);
        return list;
    }

    public void clear() {
        priorityQueue.removeIf(o -> true);
        normalQueue.removeIf(o -> true);
    }
}