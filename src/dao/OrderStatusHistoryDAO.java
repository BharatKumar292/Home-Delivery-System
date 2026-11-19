
package dao;

import database.DBConnection;
import model.OrderStatusHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderStatusHistoryDAO {

    // Add a status history record
    public int addHistory(OrderStatusHistory history)
            throws SQLException {

        String sql = "INSERT INTO order_status_history "
                + "(order_id, old_status, new_status, changed_by_role) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, history.getOrderId());
            ps.setString(2, history.getOldStatus());
            ps.setString(3, history.getNewStatus());
            ps.setString(4, history.getChangedByRole());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // Get history of a particular order
    public List<OrderStatusHistory> getHistoryByOrderId(int orderId)
            throws SQLException {

        List<OrderStatusHistory> historyList = new ArrayList<>();

        String sql = "SELECT * FROM order_status_history "
                + "WHERE order_id = ? ORDER BY changed_at ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historyList.add(mapHistory(rs));
                }
            }
        }

        return historyList;
    }

    // Get all status history records
    public List<OrderStatusHistory> getAllHistory()
            throws SQLException {

        List<OrderStatusHistory> historyList = new ArrayList<>();

        String sql = "SELECT * FROM order_status_history "
                + "ORDER BY changed_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                historyList.add(mapHistory(rs));
            }
        }

        return historyList;
    }

    // Convert database row into OrderStatusHistory object
    private OrderStatusHistory mapHistory(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("changed_at");

        return new OrderStatusHistory(
            rs.getInt("history_id"),
            rs.getInt("order_id"),
            rs.getString("old_status"),
            rs.getString("new_status"),
            timestamp != null ? timestamp.toLocalDateTime() : null,
            rs.getString("changed_by_role")
        );
    }
}
