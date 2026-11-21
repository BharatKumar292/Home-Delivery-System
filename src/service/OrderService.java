
package service;

import dao.CustomerDAO;
import dao.FoodItemDAO;
import dao.OrderDAO;

import model.Customer;
import model.FoodItem;
import model.Order;
import model.OrderItem;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class OrderService {

    private final CustomerDAO customerDAO;
    private final FoodItemDAO foodItemDAO;
    private final OrderDAO orderDAO;

    /** Delivery fee grows with the priority: normal 50, high 75, express 100. */
    public static BigDecimal feeFor(int priority) {
        if (priority >= Order.PRIORITY_EXPRESS) return new BigDecimal("100.00");
        if (priority >= Order.PRIORITY_HIGH) return new BigDecimal("75.00");
        return new BigDecimal("50.00");
    }

    public OrderService() {
        customerDAO = new CustomerDAO();
        foodItemDAO = new FoodItemDAO();
        orderDAO = new OrderDAO();
    }

    // Place a new order using the customer's cart
    public int placeOrder(
            int customerId,
            String deliveryAddress,
            String deliveryArea,
            Map<Integer, Integer> cart,
            int priority) throws SQLException {

        // Validate customer ID
        if (customerId <= 0) {
            throw new IllegalArgumentException(
                "Invalid customer ID."
            );
        }

        // Check customer exists
        Customer customer = customerDAO.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer does not exist."
            );
        }

        // Validate delivery address
        if (deliveryAddress == null ||
            deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Delivery address is required."
            );
        }

        // Validate cart
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException(
                "Cart cannot be empty."
            );
        }

        // Validate priority
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException(
                "Priority must be between 1 and 5."
            );
        }

        // Create new order
        Order order = new Order(
            customerId,
            deliveryAddress.trim(),
            feeFor(priority),
            priority
        );
        order.setDeliveryArea(deliveryArea);

        // Read actual food details from database
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {

            int foodId = entry.getKey();
            Integer quantity = entry.getValue();

            if (foodId <= 0 || quantity == null || quantity <= 0) {
                throw new IllegalArgumentException(
                    "Invalid food ID or quantity."
                );
            }

            FoodItem food = foodItemDAO.getFoodItemById(foodId);

            if (food == null) {
                throw new IllegalArgumentException(
                    "Food item not found. ID: " + foodId
                );
            }

            if (!food.isAvailability()) {
                throw new IllegalArgumentException(
                    food.getFoodName() + " is not available."
                );
            }

            if (food.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                    "Insufficient stock for " + food.getFoodName()
                );
            }

            // Use database name and price, not GUI values
            OrderItem item = new OrderItem(
                0,
                0,
                food.getFoodId(),
                food.getFoodName(),
                quantity,
                food.getPrice()
            );

            order.addItem(item);
        }

        // DAO saves order, items and deducts stock transactionally
        return orderDAO.addOrder(order);
    }

    // Get order by ID
    public Order getOrderById(int orderId) throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                "Invalid order ID."
            );
        }

        return orderDAO.getOrderById(orderId);
    }

    // Get customer's order history
    public List<Order> getCustomerOrderHistory(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                "Invalid customer ID."
            );
        }

        return orderDAO.getOrdersByCustomerId(customerId);
    }
}
