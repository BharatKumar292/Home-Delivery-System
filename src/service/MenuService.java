package service;

import dao.CategoryDAO;
import dao.FoodItemDAO;
import dsa.BinarySearchTree;
import model.Category;
import model.FoodItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * The menu. Food items are loaded from the database into our own Binary Search
 * Tree (key = food name), so the menu can be shown in sorted order and searched
 * by name prefix without scanning every item.
 * Call reload() after the admin changes the menu.
 */
public class MenuService {

    private final FoodItemDAO foodDAO = new FoodItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final BinarySearchTree<String, FoodItem> menuTree = new BinarySearchTree<>();
    private List<Category> categories = new ArrayList<>();

    /** Reads the whole menu from the database and rebuilds the tree. */
    public synchronized void reload() throws SQLException {
        List<FoodItem> items = foodDAO.getAllFoodItems();
        categories = categoryDAO.getAllCategories();

        menuTree.clear();
        for (FoodItem item : items) menuTree.insert(keyOf(item), item);
    }

    /** All items sorted by name (in-order traversal of the BST). */
    public synchronized List<FoodItem> getSortedMenu(boolean onlyAvailable) {
        List<FoodItem> result = new ArrayList<>();
        menuTree.inOrder((key, item) -> {
            if (!onlyAvailable || isOrderable(item)) result.add(item);
        });
        return result;
    }

    /** Items whose name starts with the text (case ignored), sorted by name. */
    public synchronized List<FoodItem> searchByPrefix(String text, boolean onlyAvailable) {
        String prefix = text == null ? "" : text.trim().toLowerCase();
        if (prefix.isEmpty()) return getSortedMenu(onlyAvailable);

        List<FoodItem> result = new ArrayList<>();
        // every key that starts with the prefix lies between prefix and prefix + highest char
        menuTree.range(prefix, prefix + Character.MAX_VALUE, (key, item) -> {
            if (!onlyAvailable || isOrderable(item)) result.add(item);
        });
        return result;
    }

    /** Items of one category, sorted by name. */
    public synchronized List<FoodItem> getByCategory(int categoryId, boolean onlyAvailable) {
        List<FoodItem> result = new ArrayList<>();
        menuTree.inOrder((key, item) -> {
            if (item.getCategoryId() == categoryId
                    && (!onlyAvailable || isOrderable(item))) {
                result.add(item);
            }
        });
        return result;
    }

    public synchronized List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public synchronized String categoryName(int categoryId) {
        for (Category c : categories) {
            if (c.getCategoryId() == categoryId) return c.getCategoryName();
        }
        return "?";
    }

    public synchronized int menuSize() { return menuTree.size(); }

    public synchronized int treeHeight() { return menuTree.height(); }

    // ---------- admin operations (database first, then refresh the tree) ----------

    public int addFood(FoodItem food) throws SQLException {
        validate(food);
        int id = foodDAO.addFoodItem(food);
        reload();
        return id;
    }

    public void updateFood(FoodItem food) throws SQLException {
        validate(food);
        if (!foodDAO.updateFoodItem(food)) {
            throw new IllegalArgumentException("Food item not found.");
        }
        reload();
    }

    public void setAvailability(int foodId, boolean available) throws SQLException {
        foodDAO.updateAvailability(foodId, available);
        reload();
    }

    public void setStock(int foodId, int quantity) throws SQLException {
        if (quantity < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        foodDAO.updateStockQuantity(foodId, quantity);
        reload();
    }

    public int addCategory(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        int id = categoryDAO.addCategory(new Category(0, name.trim()));
        reload();
        return id;
    }

    // ---------- internals ----------

    private static boolean isOrderable(FoodItem item) {
        return item.isAvailability() && item.getStockQuantity() > 0;
    }

    // "name#id": unique even if two categories have the same food name
    private static String keyOf(FoodItem item) {
        return item.getFoodName().trim().toLowerCase()
             + "#" + String.format("%08d", item.getFoodId());
    }

    private void validate(FoodItem food) {
        if (food == null) throw new IllegalArgumentException("Food item cannot be null.");
        if (food.getFoodName() == null || food.getFoodName().trim().isEmpty()) {
            throw new IllegalArgumentException("Food name is required.");
        }
        if (food.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Choose a category.");
        }
    }
}
