package dsa;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Circular (ring) queue stored in an array.
 * Used for: riders. The next free rider is taken from the front; after a delivery
 * the rider goes to the back, so work is shared fairly (round-robin).
 *
 * enqueue / dequeue: O(1) (amortised - the ring doubles when it is full)
 */
public class CircularQueue<T> {

    private Object[] ring;
    private int front;   // index of the first element
    private int size;

    public CircularQueue(int capacity) {
        ring = new Object[Math.max(2, capacity)];
    }

    public void enqueue(T value) {
        if (size == ring.length) grow();
        ring[(front + size) % ring.length] = value;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (size == 0) throw new NoSuchElementException("Ring is empty");
        T value = (T) ring[front];
        ring[front] = null;
        front = (front + 1) % ring.length;
        size--;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        return size == 0 ? null : (T) ring[front];
    }

    /** Removes the first element equal to the value, keeping the order. O(n). */
    public boolean remove(T value) {
        for (int i = 0; i < size; i++) {
            if (ring[(front + i) % ring.length].equals(value)) {
                for (int j = i; j < size - 1; j++) {
                    ring[(front + j) % ring.length] = ring[(front + j + 1) % ring.length];
                }
                ring[(front + size - 1) % ring.length] = null;
                size--;
                return true;
            }
        }
        return false;
    }

    public boolean contains(T value) {
        for (int i = 0; i < size; i++) {
            if (ring[(front + i) % ring.length].equals(value)) return true;
        }
        return false;
    }

    /** Elements from front to back (for display and tests). */
    @SuppressWarnings("unchecked")
    public java.util.List<T> toList() {
        java.util.List<T> out = new java.util.ArrayList<>(size);
        for (int i = 0; i < size; i++) out.add((T) ring[(front + i) % ring.length]);
        return out;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }

    public void clear() {
        Arrays.fill(ring, null);
        front = 0;
        size = 0;
    }

    private void grow() {
        Object[] bigger = new Object[ring.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = ring[(front + i) % ring.length];
        ring = bigger;
        front = 0;
    }
}
