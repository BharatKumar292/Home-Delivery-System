package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Order {

    public static final String DEFAULT_AREA = "Not set";

    // Priority levels (1-5). Priority 3 or more is treated as an express order.
    public static final int PRIORITY_NORMAL = 1;
    public static final int PRIORITY_HIGH = 3;
    public static final int PRIORITY_EXPRESS = 5;
    public static final int EXPRESS_THRESHOLD = 3;

    private static final Set<String> VALID_STATUSES = Set.of(
        "PENDING",
        "CONFIRMED",
        "PREPARING",
        "READY",
        "ASSIGNED",
        "OUT_FOR_DELIVERY",
        "DELIVERED",
        "REJECTED",
        "CANCELLED",
        "DELIVERY_FAILED"
    );

    private int orderId;
    private int customerId;
    private Integer riderId;
    private LocalDateTime orderDate;
    private String deliveryAddress;

    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal totalAmount;

    private int priority;
    private String orderStatus;
    private String deliveryArea = DEFAULT_AREA;

    private List<OrderItem> items;

    // Constructor for creating a new order
    public Order(int customerId, String deliveryAddress,
                 BigDecimal deliveryFee, int priority) {

        this(0, customerId, null, null, deliveryAddress,
             BigDecimal.ZERO, deliveryFee,
             BigDecimal.ZERO, priority, "PENDING");
    }

    // Constructor for retrieving an existing order from database
    public Order(int orderId, int customerId, Integer riderId,
                 LocalDateTime orderDate, String deliveryAddress,
                 BigDecimal subtotal, BigDecimal deliveryFee,
                 BigDecimal totalAmount, int priority,
                 String orderStatus) {

        if (subtotal == null ||
            subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid subtotal");
        }

        if (deliveryFee == null ||
            deliveryFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid delivery fee");
        }

        if (totalAmount == null ||
            totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid total amount");
        }

        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException(
                "Priority must be between 1 and 5"
            );
        }

        this.orderId = orderId;
        this.customerId = customerId;
        this.riderId = riderId;
        this.orderDate = orderDate;
        this.deliveryAddress = deliveryAddress;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.totalAmount = totalAmount;
        this.priority = priority;
        this.items = new ArrayList<>();

        setOrderStatus(orderStatus);
    }

    // Constructor for retrieving an existing order (with delivery area) from database
    public Order(int orderId, int customerId, Integer riderId,
                 LocalDateTime orderDate, String deliveryAddress,
                 String deliveryArea,
                 BigDecimal subtotal, BigDecimal deliveryFee,
                 BigDecimal totalAmount, int priority,
                 String orderStatus) {

        this(orderId, customerId, riderId, orderDate, deliveryAddress,
             subtotal, deliveryFee, totalAmount, priority, orderStatus);
        setDeliveryArea(deliveryArea);
    }

    /**
     * Allowed status changes. A DELIVERED / REJECTED / CANCELLED /
     * DELIVERY_FAILED order is finished and can never change again.
     */
    public static boolean isValidTransition(String from, String to) {
        if (from == null || to == null) return false;
        switch (from) {
            case "PENDING":
                return to.equals("CONFIRMED") || to.equals("REJECTED")
                    || to.equals("CANCELLED");
            case "CONFIRMED":
                return to.equals("PREPARING") || to.equals("ASSIGNED")
                    || to.equals("REJECTED") || to.equals("CANCELLED");
            case "PREPARING":
                return to.equals("READY") || to.equals("CANCELLED");
            case "READY":
                return to.equals("ASSIGNED") || to.equals("CANCELLED");
            case "ASSIGNED":
                return to.equals("OUT_FOR_DELIVERY") || to.equals("DELIVERY_FAILED");
            case "OUT_FOR_DELIVERY":
                return to.equals("DELIVERED") || to.equals("DELIVERY_FAILED");
            default:
                return false;
        }
    }

    public static boolean isValidStatus(String status) {
        return status != null && VALID_STATUSES.contains(status);
    }

    // true when the order is finished and no longer part of the live queues
    public boolean isFinished() {
        return orderStatus.equals("DELIVERED") || orderStatus.equals("REJECTED")
            || orderStatus.equals("CANCELLED") || orderStatus.equals("DELIVERY_FAILED");
    }

    // true when the customer may still cancel
    public boolean isCancellable() {
        return orderStatus.equals("PENDING") || orderStatus.equals("CONFIRMED");
    }

    public boolean isExpress() {
        return priority >= EXPRESS_THRESHOLD;
    }

    // Add an item to the order
    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Order item cannot be null"
            );
        }

        items.add(item);
        calculateAmounts();
    }

    // Calculate subtotal and total
    public void calculateAmounts() {

        subtotal = BigDecimal.ZERO;

        for (OrderItem item : items) {
            subtotal = subtotal.add(item.getSubtotal());
        }

        totalAmount = subtotal.add(deliveryFee);
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public Integer getRiderId() {
        return riderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public int getPriority() {
        return priority;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public String getDeliveryArea() {
        return deliveryArea;
    }

    public void setDeliveryArea(String deliveryArea) {
        this.deliveryArea = (deliveryArea == null || deliveryArea.isBlank())
                ? DEFAULT_AREA : deliveryArea.trim();
    }

    public void setRiderId(Integer riderId) {
        this.riderId = riderId;
    }

    public void setOrderStatus(String orderStatus) {

        if (orderStatus == null ||
            !VALID_STATUSES.contains(orderStatus)) {
            throw new IllegalArgumentException(
                "Invalid order status: " + orderStatus
            );
        }

        this.orderStatus = orderStatus;
    }
}