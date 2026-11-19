package dsa;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * FIFO queue built on our own linked nodes (front = oldest, back = newest).
 * Used for: NORMAL orders, which are served first-come-first-served.
 *
 * enqueue: O(1)   dequeue: O(1)   peek: O(1)   removeIf: O(n)
 */
public class LinkedQueue<T> implements Iterable<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> front;
    private Node<T> back;
    private int size;

    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (back == null) {
            front = back = node;
        } else {
            back.next = node;
            back = node;
        }
        size++;
    }

    public T dequeue() {
        if (front == null) throw new NoSuchElementException("Queue is empty");
        T value = front.data;
        front = front.next;
        if (front == null) back = null;
        size--;
        return value;
    }

    public T peek() {
        return front == null ? null : front.data;
    }

    /**
     * Removes every element that matches and returns them (in queue order)
     * inside a new queue. Used to promote aged orders and to drop cancelled ones.
     */
    public LinkedQueue<T> removeIf(Predicate<T> test) {
        LinkedQueue<T> removed = new LinkedQueue<>();
        Node<T> prev = null;
        Node<T> cur = front;
        while (cur != null) {
            Node<T> next = cur.next;
            if (test.test(cur.data)) {
                if (prev == null) front = next;
                else prev.next = next;
                if (cur == back) back = prev;
                size--;
                removed.enqueue(cur.data);
            } else {
                prev = cur;
            }
            cur = next;
        }
        return removed;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> cur = front;

            @Override public boolean hasNext() { return cur != null; }

            @Override public T next() {
                if (cur == null) throw new NoSuchElementException();
                T value = cur.data;
                cur = cur.next;
                return value;
            }
        };
    }
}
