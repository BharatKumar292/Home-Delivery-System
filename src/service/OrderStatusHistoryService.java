package service;

import java.sql.SQLException;
import java.util.List;

import dao.OrderDAO;
import dao.OrderStatusHistoryDAO;
import model.OrderStatusHistory;

public class OrderStatusHistoryService {

    private final OrderDAO orderDAO;
    private final OrderStatusHistoryDAO historyDAO;

    public OrderStatusHistoryService() {
        this.orderDAO = new OrderDAO();
        this.historyDAO = new OrderStatusHistoryDAO();
    }

    // Update order status and save its history together.
    public void updateOrderStatus(int orderId, String newStatus,
                                  String changedByRole) throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Status is required.");
        }

        if (changedByRole == null || changedByRole.isBlank()) {
            throw new IllegalArgumentException("User role is required.");
        }

        orderDAO.updateStatusWithHistory(
            orderId,
            newStatus,
            changedByRole
        );
    }

    // Get complete status history of one order.
    public List<OrderStatusHistory> getOrderHistory(int orderId)
            throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        // Check whether the order exists.
        if (orderDAO.getOrderById(orderId) == null) {
            throw new IllegalArgumentException("Order not found.");
        }

        return historyDAO.getHistoryByOrderId(orderId);
    }
}