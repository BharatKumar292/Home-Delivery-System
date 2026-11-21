package service;

import dsa.SinglyLinkedList;
import dsa.UndoStack;
import model.FoodItem;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A customer's shopping cart.
 *   - the lines are our own linked list
 *   - every change is pushed on our own stack, so "Undo" reverses the last change
 *
 * An undo record only stores "food X had quantity Q before", so undoing means
 * setting the quantity of X back to Q (0 means the line is removed again).
 */
public class Cart {

    /** One line of the cart. */
    public static class Line {
        private final int foodId;
        private final String name;
        private final BigDecimal unitPrice;
        private int quantity;

        Line(int foodId, String name, BigDecimal unitPrice, int quantity) {
            this.foodId = foodId;
            this.name = name;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public int getFoodId() { return foodId; }
        public String getName() { return name; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }

        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    private static class UndoRecord {
        final FoodItem food;
        final int previousQuantity;

        UndoRecord(FoodItem food, int previousQuantity) {
            this.food = food;
            this.previousQuantity = previousQuantity;
        }
    }

    private final SinglyLinkedList<Line> lines = new SinglyLinkedList<>();
    private final UndoStack<UndoRecord> undoStack = new UndoStack<>();

    /** Adds quantity of a food (creates the line when it is not there yet). */
    public void add(FoodItem food, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");

        Line line = find(food.getFoodId());
        int before = line == null ? 0 : line.quantity;
        int after = before + quantity;

        if (after > food.getStockQuantity()) {
            throw new IllegalArgumentException("Only " + food.getStockQuantity()
                + " of " + food.getFoodName() + " in stock.");
        }

        undoStack.push(new UndoRecord(food, before));
        setQuantity(food, after);
    }

    /** Changes a line to an exact quantity (0 removes it). */
    public void change(FoodItem food, int newQuantity) {
        if (newQuantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        if (newQuantity > food.getStockQuantity()) {
            throw new IllegalArgumentException("Only " + food.getStockQuantity()
                + " of " + food.getFoodName() + " in stock.");
        }

        Line line = find(food.getFoodId());
        int before = line == null ? 0 : line.quantity;
        if (before == newQuantity) return;

        undoStack.push(new UndoRecord(food, before));
        setQuantity(food, newQuantity);
    }

    public void remove(FoodItem food) {
        change(food, 0);
    }

    /** Reverses the most recent change. Returns false when there is nothing to undo. */
    public boolean undo() {
        if (undoStack.isEmpty()) return false;
        UndoRecord record = undoStack.pop();
        setQuantity(record.food, record.previousQuantity);
        return true;
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }

    public void clear() {
        lines.clear();
        undoStack.clear();
    }

    public SinglyLinkedList<Line> getLines() { return lines; }

    public boolean isEmpty() { return lines.isEmpty(); }

    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : lines) total = total.add(line.getLineTotal());
        return total;
    }

    /** foodId -> quantity, the format OrderService.placeOrder expects. */
    public Map<Integer, Integer> toMap() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (Line line : lines) map.put(line.foodId, line.quantity);
        return map;
    }

    // ---------- internals ----------

    private Line find(int foodId) {
        return lines.find(l -> l.foodId == foodId);
    }

    private void setQuantity(FoodItem food, int quantity) {
        Line line = find(food.getFoodId());

        if (quantity == 0) {
            lines.removeFirstMatch(l -> l.foodId == food.getFoodId());
        } else if (line == null) {
            lines.addLast(new Line(food.getFoodId(), food.getFoodName(),
                                   food.getPrice(), quantity));
        } else {
            line.quantity = quantity;
        }
    }
}
