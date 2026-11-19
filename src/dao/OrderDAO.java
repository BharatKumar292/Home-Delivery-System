package dao;

import database.DBConnection;
import model.Order;
import model.OrderItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * All database work for orders. Every change that touches more than one table
 * (order + items + stock + rider + history) runs inside ONE transaction, so the
 * database can never be left half updated.
 */
public class OrderDAO {

    private static final Set<String> VALID_ROLES =
            Set.of("CUSTOMER", "ADMIN", "RIDER", "SYSTEM");

    private static final String UNFINISHED_STATUSES =
            "('PENDING','CONFIRMED','PREPARING','READY','ASSIGNED','OUT_FOR_DELIVERY')";

    // =====================================================================
    //  CREATE
    // =====================================================================

    // Save order, deduct stock, save items and first history row in one transaction
    public int addOrder(Order order) throws SQLException {

        String orderSQL =
            "INSERT INTO orders (customer_id, delivery_address, " +
            "subtotal, delivery_fee, total_amount, priority, order_status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String stockSQL =
            "UPDATE food_items SET stock_quantity = stock_quantity - ? " +
            "WHERE food_id = ? AND availability = TRUE " +
            "AND stock_quantity >= ?";

        String itemSQL =
            "INSERT INTO order_items (order_id, food_id, food_name, " +
            "quantity, unit_price) VALUES (?, ?, ?, ?, ?)";

        String historySQL =
            "INSERT INTO order_status_history " +
            "(order_id, old_status, new_status, changed_by_role) " +
            "VALUES (?, NULL, ?, 'CUSTOMER')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int orderId;

                // 1. Insert order
                try (PreparedStatement ps = con.prepareStatement(
                        orderSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, order.getCustomerId());
                    ps.setString(2, joinAreaAndAddress(order));
                    ps.setBigDecimal(3, order.getSubtotal());
                    ps.setBigDecimal(4, order.getDeliveryFee());
                    ps.setBigDecimal(5, order.getTotalAmount());
                    ps.setInt(6, order.getPriority());
                    ps.setString(7, order.getOrderStatus());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Order ID was not generated");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                // 2. Deduct stock (the WHERE clause makes this safe if two people order together)
                try (PreparedStatement stockPS = con.prepareStatement(stockSQL)) {

                    for (OrderItem item : order.getItems()) {

                        stockPS.setInt(1, item.getQuantity());
                        stockPS.setInt(2, item.getFoodId());
                        stockPS.setInt(3, item.getQuantity());

                        if (stockPS.executeUpdate() == 0) {
                            throw new SQLException(
                                "Food unavailable or insufficient stock: "
                                + item.getFoodName());
                        }
                    }
                }

                // 3. Insert order items
                try (PreparedStatement ps = con.prepareStatement(itemSQL)) {

                    for (OrderItem item : order.getItems()) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getFoodId());
                        ps.setString(3, item.getFoodName());
                        ps.setInt(4, item.getQuantity());
                        ps.setBigDecimal(5, item.getUnitPrice());
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // 4. First history row
                try (PreparedStatement ps = con.prepareStatement(historySQL)) {
                    ps.setInt(1, orderId);
                    ps.setString(2, order.getOrderStatus());
                    ps.executeUpdate();
                }

                con.commit();
                return orderId;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // =====================================================================
    //  READ
    // =====================================================================

    public Order getOrderById(int orderId) throws SQLException {
        List<Order> list = queryOrders("WHERE order_id = ?", orderId);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Order> getAllOrders() throws SQLException {
        return queryOrders("ORDER BY order_date DESC, order_id DESC");
    }

    public List<Order> getOrdersByCustomerId(int customerId) throws SQLException {
        return queryOrders(
            "WHERE customer_id = ? ORDER BY order_date DESC, order_id DESC",
            customerId);
    }

    public List<Order> getOrdersByRiderId(int riderId) throws SQLException {
        return queryOrders(
            "WHERE rider_id = ? ORDER BY order_date DESC, order_id DESC",
            riderId);
    }

    /** Orders that are not finished yet (used to rebuild the queues at start-up). */
    public List<Order> getUnfinishedOrders() throws SQLException {
        return queryOrders(
            "WHERE order_status IN " + UNFINISHED_STATUSES + " ORDER BY order_date, order_id");
    }

    // =====================================================================
    //  STATUS CHANGES
    // =====================================================================

    /**
     * Changes the status of an order and writes the history row.
     * Also does what the new status needs, in the same transaction:
     *   CANCELLED / REJECTED          -> the food stock is given back
     *   DELIVERED / DELIVERY_FAILED   -> the rider is freed
     */
    public void updateStatusWithHistory(int orderId, String newStatus,
                                        String changedByRole) throws SQLException {

        newStatus = clean(newStatus);
        changedByRole = clean(changedByRole);
        validateStatusRequest(orderId, newStatus, changedByRole);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                Integer riderId = changeStatus(con, orderId, newStatus, changedByRole);

                if (newStatus.equals("CANCELLED") || newStatus.equals("REJECTED")) {
                    restoreStock(con, orderId);
                }

                if (riderId != null && (newStatus.equals("DELIVERED")
                        || newStatus.equals("DELIVERY_FAILED"))) {
                    freeRider(con, riderId);
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Gives the order to a rider: sets rider_id, status ASSIGNED, writes history
     * and marks the rider busy. Everything happens in one transaction.
     */
    public void assignRider(int orderId, int riderId, String changedByRole)
            throws SQLException {

        changedByRole = clean(changedByRole);
        validateStatusRequest(orderId, "ASSIGNED", changedByRole);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // lock the rider and make sure he is free
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT availability, active_deliveries FROM riders " +
                        "WHERE rider_id = ? FOR UPDATE")) {

                    ps.setInt(1, riderId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Rider not found.");
                        }
                        if (!rs.getBoolean("availability")
                                || rs.getInt("active_deliveries") > 0) {
                            throw new IllegalStateException(
                                "Rider is not free right now.");
                        }
                    }
                }

                changeStatus(con, orderId, "ASSIGNED", changedByRole);

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE orders SET rider_id = ? WHERE order_id = ?")) {
                    ps.setInt(1, riderId);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE riders SET availability = FALSE, " +
                        "active_deliveries = active_deliveries + 1 " +
                        "WHERE rider_id = ?")) {
                    ps.setInt(1, riderId);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // =====================================================================
    //  PRIVATE HELPERS
    // =====================================================================

    // Locks the order row, checks the status rule, updates it, writes history.
    // Returns the rider id of the order (or null).
    private Integer changeStatus(Connection con, int orderId,
                                 String newStatus, String role) throws SQLException {

        String oldStatus;
        Integer riderId;

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT order_status, rider_id FROM orders " +
                "WHERE order_id = ? FOR UPDATE")) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Order not found.");
                }
                oldStatus = rs.getString("order_status");
                riderId = (Integer) rs.getObject("rider_id");
            }
        }

        if (!Order.isValidTransition(oldStatus, newStatus)) {
            throw new IllegalStateException(
                "An order that is " + oldStatus + " cannot become " + newStatus + ".");
        }

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE orders SET order_status = ? WHERE order_id = ?")) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO order_status_history " +
                "(order_id, old_status, new_status, changed_by_role) " +
                "VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, orderId);
            ps.setString(2, oldStatus);
            ps.setString(3, newStatus);
            ps.setString(4, role);
            ps.executeUpdate();
        }

        return riderId;
    }

    // Put the quantities of the order back into the food stock
    private void restoreStock(Connection con, int orderId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE food_items f JOIN order_items i ON i.food_id = f.food_id " +
                "SET f.stock_quantity = f.stock_quantity + i.quantity " +
                "WHERE i.order_id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    // The rider finished a delivery: one less active delivery, free again when none left
    private void freeRider(Connection con, int riderId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE riders SET " +
                // MySQL evaluates SET from left to right, so availability must
                // come first: it has to see the OLD active_deliveries value.
                "availability = (active_deliveries - 1 <= 0), " +
                "active_deliveries = GREATEST(active_deliveries - 1, 0) " +
                "WHERE rider_id = ?")) {
            ps.setInt(1, riderId);
            ps.executeUpdate();
        }
    }

    private void validateStatusRequest(int orderId, String status, String role) {
        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }
        if (!Order.isValidStatus(status)) {
            throw new IllegalArgumentException("Invalid order status.");
        }
        if (!VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException("Invalid user role.");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    // Reads orders first, closes the result set, and only then loads the items
    private List<Order> queryOrders(String clause, Object... params)
            throws SQLException {

        List<Order> orders = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM orders " + clause)) {

                for (int i = 0; i < params.length; i++) {
                    ps.setObject(i + 1, params[i]);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(mapOrder(rs));
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM order_items WHERE order_id = ?")) {

                for (Order order : orders) {
                    ps.setInt(1, order.getOrderId());

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            order.addItem(new OrderItem(
                                rs.getInt("order_item_id"),
                                rs.getInt("order_id"),
                                rs.getInt("food_id"),
                                rs.getString("food_name"),
                                rs.getInt("quantity"),
                                rs.getBigDecimal("unit_price")));
                        }
                    }
                }
            }
        }

        return orders;
    }

    // The orders table has no area column (the schema is kept as designed), so the
    // delivery area is stored in front of the address as "[Area] address".
    private static String joinAreaAndAddress(Order order) {
        String stored = "[" + order.getDeliveryArea() + "] " + order.getDeliveryAddress();
        if (stored.length() > 255) {
            throw new IllegalArgumentException("Address is too long (maximum about 200 characters).");
        }
        return stored;
    }

    // Convert database row into Order object
    private Order mapOrder(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("order_date");

        String address = rs.getString("delivery_address");
        String area = Order.DEFAULT_AREA;
        java.util.regex.Matcher m =
            java.util.regex.Pattern.compile("^\\[(.+?)\\] (.*)$", java.util.regex.Pattern.DOTALL)
                .matcher(address);
        if (m.matches()) {
            area = m.group(1);
            address = m.group(2);
        }

        return new Order(
            rs.getInt("order_id"),
            rs.getInt("customer_id"),
            (Integer) rs.getObject("rider_id"),
            timestamp != null ? timestamp.toLocalDateTime() : null,
            address,
            area,
            rs.getBigDecimal("subtotal"),
            rs.getBigDecimal("delivery_fee"),
            rs.getBigDecimal("total_amount"),
            rs.getInt("priority"),
            rs.getString("order_status")
        );
    }
}
