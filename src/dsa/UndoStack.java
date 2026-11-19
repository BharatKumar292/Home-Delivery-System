package dsa;

import java.util.NoSuchElementException;

/**
 * LIFO stack built on our own linked nodes.
 * Used for: "Undo last cart action" (the most recent action is undone first).
 *
 * push: O(1)   pop: O(1)   peek: O(1)
 */
public class UndoStack<T> {

    private static class Node<T> {
        T data;
        Node<T> below;
        Node(T data, Node<T> below) { this.data = data; this.below = below; }
    }

    private Node<T> top;
    private int size;

    public void push(T value) {
        top = new Node<>(value, top);
        size++;
    }

    public T pop() {
        if (top == null) throw new NoSuchElementException("Nothing to undo");
        T value = top.data;
        top = top.below;
        size--;
        return value;
    }

    public T peek() {
        return top == null ? null : top.data;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }
}
