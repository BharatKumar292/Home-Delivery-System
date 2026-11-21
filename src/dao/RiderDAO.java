package dao;

import database.DBConnection;
import model.Rider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RiderDAO {

    public List<Rider> getAllRiders() throws SQLException {
        List<Rider> riders = new ArrayList<>();

        String sql = "SELECT * FROM riders ORDER BY rider_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                riders.add(mapRider(rs));
            }
        }

        return riders;
    }

    /** Riders that are on duty and have no delivery. Used to fill the rider ring. */
    public List<Rider> getFreeRiders() throws SQLException {
        List<Rider> riders = new ArrayList<>();

        String sql = "SELECT * FROM riders "
                   + "WHERE availability = TRUE AND active_deliveries = 0 "
                   + "ORDER BY rider_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                riders.add(mapRider(rs));
            }
        }

        return riders;
    }

    public Rider getRiderById(int riderId) throws SQLException {
        String sql = "SELECT * FROM riders WHERE rider_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, riderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRider(rs);
                }
            }
        }

        return null;
    }

    public Rider getRiderByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM riders WHERE phone = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRider(rs);
                }
            }
        }

        return null;
    }

    public int addRider(Rider rider) throws SQLException {
        String sql = "INSERT INTO riders "
                + "(rider_name, phone, vehicle_type, availability, active_deliveries) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, rider.getRiderName());
            ps.setString(2, rider.getPhone());
            ps.setString(3, rider.getVehicleType());
            ps.setBoolean(4, rider.isAvailability());
            ps.setInt(5, rider.getActiveDeliveries());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    public boolean updateRider(Rider rider) throws SQLException {
        String sql = "UPDATE riders SET rider_name = ?, phone = ?, "
                + "vehicle_type = ?, availability = ?, active_deliveries = ? "
                + "WHERE rider_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rider.getRiderName());
            ps.setString(2, rider.getPhone());
            ps.setString(3, rider.getVehicleType());
            ps.setBoolean(4, rider.isAvailability());
            ps.setInt(5, rider.getActiveDeliveries());
            ps.setInt(6, rider.getRiderId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAvailability(int riderId, boolean availability)
            throws SQLException {

        String sql = "UPDATE riders SET availability = ? WHERE rider_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, availability);
            ps.setInt(2, riderId);

            return ps.executeUpdate() > 0;
        }
    }

    private Rider mapRider(ResultSet rs) throws SQLException {
        return new Rider(
                rs.getInt("rider_id"),
                rs.getString("rider_name"),
                rs.getString("phone"),
                rs.getString("vehicle_type"),
                rs.getBoolean("availability"),
                rs.getInt("active_deliveries")
        );
    }
}