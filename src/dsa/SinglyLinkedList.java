package dsa;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

public class SinglyLinkedList<T> implements Iterable<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { 
            this.data = data; 
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        if (tail == null) 
            tail = node;
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        }
        Node<T> cur = head;
        for (int i = 0; i < index; i++) 
            cur = cur.next;
        return cur.data;
    }

    // Returns the first element that matches, or null. 
    public T find(Predicate<T> test) {
        for (Node<T> cur = head; cur != null; cur = cur.next) {
            if (test.test(cur.data)) 
                return cur.data;
        }
        return null;
    }

    // Removes the first element that matches. Returns true if one was removed. 
    public boolean removeFirstMatch(Predicate<T> test) {
        Node<T> prev = null;
        Node<T> cur = head;
        while (cur != null) {
            if (test.test(cur.data)) {
                if (prev == null) 
                    head = cur.next;
                else 
                    prev.next = cur.next;
                if (cur == tail) 
                    tail = prev;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public void clear() {
        head = tail = null;
        size = 0;
    }

    public int size() { 
        return size; 
    }

    public boolean isEmpty() { 
        return size == 0; 
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> cur = head;

            @Override public boolean hasNext() { 
                return cur != null; 
            }

            @Override public T next() {
                if (cur == null) 
                    throw new NoSuchElementException();
                T value = cur.data;
                cur = cur.next;
                return value;
            }
        };
    }
}