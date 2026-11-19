
package dao;

import database.DBConnection;
import model.FoodItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodItemDAO {

    // Get all food items
    public List<FoodItem> getAllFoodItems() throws SQLException {

        List<FoodItem> foodItems = new ArrayList<>();

        String sql = "SELECT * FROM food_items";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                FoodItem food = new FoodItem(
                    rs.getInt("food_id"),
                    rs.getString("food_name"),
                    rs.getInt("category_id"),
                    rs.getString("description"),
                    rs.getBigDecimal("price"),
                    rs.getInt("stock_quantity"),
                    rs.getBoolean("availability")
                );

                foodItems.add(food);
            }
        }

        return foodItems;
    }

    // Get food item by ID
    public FoodItem getFoodItemById(int foodId) throws SQLException {

        String sql = "SELECT * FROM food_items WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, foodId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new FoodItem(
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getInt("category_id"),
                        rs.getString("description"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock_quantity"),
                        rs.getBoolean("availability")
                    );
                }
            }
        }

        return null;
    }

    // Search food by name
    public List<FoodItem> searchFoodByName(String foodName)
            throws SQLException {

        List<FoodItem> foodItems = new ArrayList<>();

        String sql = "SELECT * FROM food_items WHERE food_name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + foodName + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    FoodItem food = new FoodItem(
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getInt("category_id"),
                        rs.getString("description"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock_quantity"),
                        rs.getBoolean("availability")
                    );

                    foodItems.add(food);
                }
            }
        }

        return foodItems;
    }

    // Add new food item
    public int addFoodItem(FoodItem food) throws SQLException {

        String sql = "INSERT INTO food_items " +
            "(food_name, category_id, description, price, stock_quantity, availability) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, food.getFoodName());
            ps.setInt(2, food.getCategoryId());
            ps.setString(3, food.getDescription());
            ps.setBigDecimal(4, food.getPrice());
            ps.setInt(5, food.getStockQuantity());
            ps.setBoolean(6, food.isAvailability());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // Update complete food item
    public boolean updateFoodItem(FoodItem food) throws SQLException {

        String sql = "UPDATE food_items SET " +
            "food_name = ?, category_id = ?, description = ?, " +
            "price = ?, stock_quantity = ?, availability = ? " +
            "WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, food.getFoodName());
            ps.setInt(2, food.getCategoryId());
            ps.setString(3, food.getDescription());
            ps.setBigDecimal(4, food.getPrice());
            ps.setInt(5, food.getStockQuantity());
            ps.setBoolean(6, food.isAvailability());
            ps.setInt(7, food.getFoodId());

            return ps.executeUpdate() > 0;
        }
    }

    // Update food availability
    public boolean updateAvailability(int foodId, boolean availability)
            throws SQLException {

        String sql = "UPDATE food_items SET availability = ? WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, availability);
            ps.setInt(2, foodId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update food stock quantity
    public boolean updateStockQuantity(int foodId, int quantity)
            throws SQLException {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Stock quantity cannot be negative."
            );
        }

        String sql = "UPDATE food_items SET stock_quantity = ? WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, foodId);

            return ps.executeUpdate() > 0;
        }
    }
}
