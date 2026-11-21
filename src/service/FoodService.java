
package service;

import dao.FoodItemDAO;
import model.FoodItem;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class FoodService {

    private final FoodItemDAO foodItemDAO;

    public FoodService() {
        this.foodItemDAO = new FoodItemDAO();
    }

    // Get all available food items
    public List<FoodItem> getAvailableFoodItems()
            throws SQLException {

        List<FoodItem> allItems = foodItemDAO.getAllFoodItems();

        return allItems.stream()
                .filter(item -> item.isAvailability()
                        && item.getStockQuantity() > 0)
                .toList();
    }

    // Search food by name
    public List<FoodItem> searchFood(String foodName)
            throws SQLException {

        if (foodName == null || foodName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Food name cannot be empty."
            );
        }

        return foodItemDAO.searchFoodByName(foodName.trim());
    }

    // Get food item by ID
    public FoodItem getFoodById(int foodId)
            throws SQLException {

        if (foodId <= 0) {
            throw new IllegalArgumentException(
                "Invalid food ID."
            );
        }

        return foodItemDAO.getFoodItemById(foodId);
    }

    // Add a new food item
    public int addFoodItem(FoodItem food)
            throws SQLException {

        validateFood(food);

        return foodItemDAO.addFoodItem(food);
    }

    // Update food details
    public boolean updateFoodItem(FoodItem food)
            throws SQLException {

        if (food == null || food.getFoodId() <= 0) {
            throw new IllegalArgumentException(
                "Invalid food item."
            );
        }

        validateFood(food);

        return foodItemDAO.updateFoodItem(food);
    }

    // Update food availability
    public boolean updateAvailability(int foodId, boolean availability)
            throws SQLException {

        if (foodId <= 0) {
            throw new IllegalArgumentException(
                "Invalid food ID."
            );
        }

        return foodItemDAO.updateAvailability(foodId, availability);
    }

    // Update stock quantity
    public boolean updateStockQuantity(int foodId, int quantity)
            throws SQLException {

        if (foodId <= 0) {
            throw new IllegalArgumentException(
                "Invalid food ID."
            );
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Stock quantity cannot be negative."
            );
        }

        return foodItemDAO.updateStockQuantity(foodId, quantity);
    }

    // Validate food details
    private void validateFood(FoodItem food) {

        if (food == null) {
            throw new IllegalArgumentException(
                "Food item cannot be null."
            );
        }

        if (food.getFoodName() == null ||
            food.getFoodName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Food name is required."
            );
        }

        if (food.getCategoryId() <= 0) {
            throw new IllegalArgumentException(
                "Valid category is required."
            );
        }

        if (food.getPrice() == null ||
            food.getPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Food price must be greater than zero."
            );
        }

        if (food.getStockQuantity() < 0) {
            throw new IllegalArgumentException(
                "Stock quantity cannot be negative."
            );
        }
    }
}
