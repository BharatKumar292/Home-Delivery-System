package service;

import dao.OrderDAO;
import dsa.HashTable;
import model.Order;
import model.Rider;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class DeliveryService {

    // What happened when the admin pressed "Dispatch next order". 
    public static class DispatchResult {
        private final Order order;
        private final Rider rider;

        DispatchResult(Order order, Rider rider) {
            this.order = order;
            this.rider = rider;
        }

        public Order getOrder() { 
            return order; 
        }
        public Rider getRider() { 
            return rider; 
        }
    }

    private final OrderService orderService;
    private final RiderService riderService;
    private final MenuService menuService;
    private final OrderDAO orderDAO = new OrderDAO();

    private final HashTable<Integer, Order> orderTable = new HashTable<>(64);
    private final OrderDispatcher dispatcher = new OrderDispatcher();

    public DeliveryService(OrderService orderService, RiderService riderService,
                           MenuService menuService) {
        this.orderService = orderService;
        this.riderService = riderService;
        this.menuService = menuService;
    }

    //  START-UP
    // Rebuilds the in-memory structures from the database. 
    public synchronized void loadFromDatabase() throws SQLException {
        orderTable.clear();
        dispatcher.clear();
        riderService.loadRing();

        for (Order order : orderDAO.getUnfinishedOrders()) {
            orderTable.put(order.getOrderId(), order);
            if (isWaitingForRider(order)) dispatcher.add(order);
        }
    }

    //  CUSTOMER

    public synchronized int placeOrder(int customerId, String address,
                                       Map<Integer, Integer> cart, int priority)
            throws SQLException {

        int orderId = orderService.placeOrder(customerId, address, cart, priority);

        Order order = orderDAO.getOrderById(orderId);
        orderTable.put(orderId, order);   // instant lookup
        dispatcher.add(order);            // heap (express) or FIFO queue (normal)
        menuService.reload();             // stock has changed
        return orderId;
    }

    // Finds an order: hash table first (O(1)), database for old finished orders. 
    public synchronized Order trackOrder(int orderId) throws SQLException {
        if (orderId <= 0) 
            throw new IllegalArgumentException("Invalid order ID.");

        Order order = orderTable.get(orderId);
        if (order != null) 
            return order;

        return orderDAO.getOrderById(orderId);
    }

    public synchronized void cancelByCustomer(int orderId, int customerId)
            throws SQLException {

        Order order = trackOrder(orderId);
        if (order == null) 
            throw new IllegalArgumentException("Order not found.");
        if (order.getCustomerId() != customerId) {
            throw new IllegalArgumentException("This is not your order.");
        }
        if (!order.isCancellable()) {
            throw new IllegalStateException(
                "Order is " + order.getOrderStatus() + " and can no longer be cancelled.");
        }

        orderDAO.updateStatusWithHistory(orderId, "CANCELLED", "CUSTOMER");
        dispatcher.remove(orderId);
        refresh(orderId);
        menuService.reload();             // stock was given back
    }

    //  ADMIN
    public synchronized void rejectOrder(int orderId) throws SQLException {
        orderDAO.updateStatusWithHistory(orderId, "REJECTED", "ADMIN");
        dispatcher.remove(orderId);
        refresh(orderId);
        menuService.reload();             // stock was given back
    }

    public synchronized DispatchResult dispatchNext() throws SQLException {

        Order next = dispatcher.peekNext();
        if (next == null) {
            throw new IllegalStateException("There are no orders waiting.");
        }

        Integer riderId = riderService.peekNextFreeRiderId();
        if (riderId == null) {
            throw new IllegalStateException("No rider is free right now.");
        }

        // make sure the order is still waiting (it may have been changed meanwhile)
        Order fresh = orderDAO.getOrderById(next.getOrderId());
        if (fresh == null || !isWaitingForRider(fresh)) {
            dispatcher.remove(next.getOrderId());
            refresh(next.getOrderId());
            return dispatchNext();
        }

        if (fresh.getOrderStatus().equals("PENDING")) {
            orderDAO.updateStatusWithHistory(fresh.getOrderId(), "CONFIRMED", "ADMIN");
        }
        orderDAO.assignRider(fresh.getOrderId(), riderId, "ADMIN");

        // the database accepted it, so now update the in-memory structures
        dispatcher.remove(fresh.getOrderId());
        riderService.takeFromRing(riderId);
        refresh(fresh.getOrderId());

        return new DispatchResult(orderTable.get(fresh.getOrderId()),
                                  riderService.getRider(riderId));
    }

    public synchronized List<Order> getPriorityQueueView() { 
        return dispatcher.priorityOrders(); 
    }

    public synchronized List<Order> getNormalQueueView() { 
        return dispatcher.normalOrders(); 
    }

    public synchronized int getWaitingCount() {
        return dispatcher.priorityCount() + dispatcher.normalCount();
    }

    // Orders that are in the system and not finished, newest first (for the admin table). 
    public synchronized List<Order> getLiveOrders() {
        List<Order> list = new ArrayList<>();
        orderTable.forEach(e -> list.add(e.getValue()));
        list.sort((a, b) -> Integer.compare(b.getOrderId(), a.getOrderId()));
        return list;
    }

    //  RIDER
    public synchronized List<Order> getRiderOrders(int riderId) throws SQLException {
        List<Order> list = new ArrayList<>();
        for (Order o : orderDAO.getOrdersByRiderId(riderId)) {
            if (!o.isFinished()) list.add(o);
        }
        return list;
    }

    public synchronized void markPickedUp(int orderId, int riderId) throws SQLException {
        checkRiderOwnsOrder(orderId, riderId);
        orderDAO.updateStatusWithHistory(orderId, "OUT_FOR_DELIVERY", "RIDER");
        refresh(orderId);
    }

    public synchronized void markDelivered(int orderId, int riderId) throws SQLException {
        checkRiderOwnsOrder(orderId, riderId);
        orderDAO.updateStatusWithHistory(orderId, "DELIVERED", "RIDER");
        riderFinished(orderId, riderId);
    }

    public synchronized void markDeliveryFailed(int orderId, int riderId) throws SQLException {
        checkRiderOwnsOrder(orderId, riderId);
        orderDAO.updateStatusWithHistory(orderId, "DELIVERY_FAILED", "RIDER");
        riderFinished(orderId, riderId);
    }

    //  INTERNALS
    // waiting = in a queue, not yet given to a rider
    private static boolean isWaitingForRider(Order o) {
        return o.getOrderStatus().equals("PENDING")
            || (o.getOrderStatus().equals("CONFIRMED") && o.getRiderId() == null);
    }

    private void checkRiderOwnsOrder(int orderId, int riderId) throws SQLException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) 
            throw new IllegalArgumentException("Order not found.");
        if (order.getRiderId() == null || order.getRiderId() != riderId) {
            throw new IllegalArgumentException("This order is not assigned to you.");
        }
    }

    // after DELIVERED / DELIVERY_FAILED the rider goes to the back of the ring
    private void riderFinished(int orderId, int riderId) throws SQLException {
        refresh(orderId);
        Rider rider = riderService.getRider(riderId);
        if (rider != null && rider.isAvailability() && rider.getActiveDeliveries() == 0) {
            riderService.returnToRing(riderId);
        }
    }

    // reload one order from the database and keep the hash table in step
    private void refresh(int orderId) throws SQLException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null || order.isFinished()) 
            orderTable.remove(orderId);
        else 
            orderTable.put(orderId, order);
    }
}