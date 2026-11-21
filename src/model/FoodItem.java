package model;

import java.math.BigDecimal;

public class FoodItem {

    private int foodId;
    private String foodName;
    private int categoryId;
    private String description;
    private BigDecimal price;
    private int stockQuantity;
    private boolean availability;

    public FoodItem(int foodId, String foodName, int categoryId,
                    String description, BigDecimal price,
                    int stockQuantity, boolean availability) {

        setPrice(price);
        setStockQuantity(stockQuantity);

        this.foodId = foodId;
        this.foodName = foodName;
        this.categoryId = categoryId;
        this.description = description;
        this.availability = availability;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public boolean isAvailability() {
        return availability;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(BigDecimal price) {
        if (price == null ||
            price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Price must be greater than zero"
            );
        }

        this.price = price;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                "Stock quantity cannot be negative"
            );
        }

        this.stockQuantity = stockQuantity;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }
}