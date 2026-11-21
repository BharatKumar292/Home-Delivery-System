package dsa;

import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * Array based binary heap. The element that comes FIRST according to the
 * comparator sits at the root, so:
 *   - for a MAX-heap give a comparator that puts the biggest value first
 *     (PriorityOrderQueue does this for urgent orders)
 *   - for a MIN-heap give a normal ascending comparator
 *     (Dijkstra uses this to pick the closest location)
 *
 * insert: O(log n)   poll: O(log n)   peek: O(1)   rebuild (heapify): O(n)
 */
public class BinaryHeap<T> {

    private Object[] data = new Object[16];
    private int size;
    private final Comparator<? super T> order;

    public BinaryHeap(Comparator<? super T> order) {
        this.order = order;
    }

    public void insert(T value) {
        if (size == data.length) data = Arrays.copyOf(data, data.length * 2);
        data[size] = value;
        siftUp(size);
        size++;
    }

    public T poll() {
        if (size == 0) throw new NoSuchElementException("Heap is empty");
        T top = at(0);
        size--;
        data[0] = data[size];
        data[size] = null;
        if (size > 0) siftDown(0);
        return top;
    }

    public T peek() {
        return size == 0 ? null : at(0);
    }

    /** Removes every element that matches (returns how many). Rebuilds the heap in O(n). */
    public int removeIf(Predicate<T> test) {
        int kept = 0;
        for (int i = 0; i < size; i++) {
            T item = at(i);
            if (!test.test(item)) data[kept++] = item;
        }
        int removed = size - kept;
        for (int i = kept; i < size; i++) data[i] = null;
        size = kept;
        rebuild();
        return removed;
    }

    /**
     * Restores the heap order of the whole array (bottom-up heapify, O(n)).
     * Needed when the priority of waiting elements changes over time (aging).
     */
    public void rebuild() {
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i);
    }

    /** All elements, best first, without changing this heap. O(n log n). */
    @SuppressWarnings("unchecked")
    public java.util.List<T> toSortedList() {
        BinaryHeap<T> copy = new BinaryHeap<>(order);
        copy.data = Arrays.copyOf(data, Math.max(size, 1));
        copy.size = size;
        java.util.List<T> result = new java.util.ArrayList<>(size);
        while (!copy.isEmpty()) result.add(copy.poll());
        return result;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }

    // ---------- internals ----------

    @SuppressWarnings("unchecked")
    private T at(int i) { return (T) data[i]; }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (order.compare(at(i), at(parent)) >= 0) break;
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int best = i;
            if (left < size && order.compare(at(left), at(best)) < 0) best = left;
            if (right < size && order.compare(at(right), at(best)) < 0) best = right;
            if (best == i) return;
            swap(i, best);
            i = best;
        }
    }

    private void swap(int a, int b) {
        Object tmp = data[a];
        data[a] = data[b];
        data[b] = tmp;
    }
}
