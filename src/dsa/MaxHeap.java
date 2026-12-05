package dsa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

public class MaxHeap<T> {

    private Object[] data = new Object[16];
    private int size;
    private final Comparator<? super T> comparator;

    public MaxHeap(Comparator<? super T> comparator) {
        this.comparator = comparator;
    }

    // Adds a value at the end, then moves it up until the heap rule is true again. 
    public void insert(T value) {
        if (size == data.length) 
            data = Arrays.copyOf(data, data.length * 2);
        data[size] = value;
        siftUp(size);
        size++;
    }

    // Removes and returns the element with the highest priority. 
    public T extractMax() {
        if (size == 0) 
            throw new NoSuchElementException("Heap is empty");
        T max = at(0);
        size--;
        data[0] = data[size];          // last element goes to the root
        data[size] = null;
        if (size > 0) siftDown(0);     // and moves down to its place
        return max;
    }

    // Returns the highest priority element without removing it (null if empty). 
    public T peek() {
        return size == 0 ? null : at(0);
    }

    // Removes every element that matches (returns how many). Rebuilds the heap in O(n). 
    public int removeIf(Predicate<T> test) {
        int kept = 0;
        for (int i = 0; i < size; i++) {
            T item = at(i);
            if (!test.test(item)) data[kept++] = item;
        }
        int removed = size - kept;
        for (int i = kept; i < size; i++) 
            data[i] = null;
        size = kept;
        rebuild();
        return removed;
    }

   
    public void rebuild() {
        for (int i = size / 2 - 1; i >= 0; i--) 
            siftDown(i);
    }

    // All elements, highest priority first, without changing this heap. O(n log n). 
    public List<T> toSortedList() {
        MaxHeap<T> copy = new MaxHeap<>(comparator);
        copy.data = Arrays.copyOf(data, Math.max(size, 1));
        copy.size = size;
        List<T> result = new ArrayList<>(size);
        while (!copy.isEmpty()) result.add(copy.extractMax());
        return result;
    }

    public boolean isEmpty() { 
        return size == 0; 
    }

    public int size() { 
        return size; 
    }

    //  internals 

    @SuppressWarnings("unchecked")
    private T at(int i) { 
        return (T) data[i]; 
    }

    // move the element at index i up while it is bigger than its parent
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (comparator.compare(at(i), at(parent)) <= 0) 
                break;
            swap(i, parent);
            i = parent;
        }
    }

    // move the element at index i down while one of its children is bigger
    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int largest = i;
            if (left < size && comparator.compare(at(left), at(largest)) > 0) 
                largest = left;
            if (right < size && comparator.compare(at(right), at(largest)) > 0) 
                largest = right;
            if (largest == i) 
                return;
            swap(i, largest);
            i = largest;
        }
    }

    private void swap(int a, int b) {
        Object tmp = data[a];
        data[a] = data[b];
        data[b] = tmp;
    }
}
