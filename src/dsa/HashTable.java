package dsa;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Hash table with separate chaining (every bucket is a linked chain).
 * When the load factor passes 0.75 the table doubles and every entry is re-hashed.
 * Used for: finding an order by its ID instantly (tracking, cancel, status update)
 * and for counting items in reports.
 *
 * put / get / remove: average O(1), worst case O(n)
 */
public class HashTable<K, V> {

    public static class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        public K getKey() { return key; }
        public V getValue() { return value; }
    }

    private static final double MAX_LOAD = 0.75;

    private Entry<K, V>[] buckets;
    private int size;

    public HashTable() {
        this(16);
    }

    @SuppressWarnings("unchecked")
    public HashTable(int capacity) {
        buckets = (Entry<K, V>[]) new Entry[Math.max(4, capacity)];
    }

    public void put(K key, V value) {
        int index = indexFor(key, buckets.length);

        for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(key)) {          // key already present: replace the value
                e.value = value;
                return;
            }
        }

        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;

        if ((double) size / buckets.length > MAX_LOAD) resize();
    }

    public V get(K key) {
        for (Entry<K, V> e = buckets[indexFor(key, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) return e.value;
        }
        return null;
    }

    public boolean containsKey(K key) {
        for (Entry<K, V> e = buckets[indexFor(key, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) return true;
        }
        return false;
    }

    public V remove(K key) {
        int index = indexFor(key, buckets.length);
        Entry<K, V> prev = null;
        for (Entry<K, V> e = buckets[index]; e != null; prev = e, e = e.next) {
            if (e.key.equals(key)) {
                if (prev == null) buckets[index] = e.next;
                else prev.next = e.next;
                size--;
                return e.value;
            }
        }
        return null;
    }

    public void forEach(Consumer<Entry<K, V>> action) {
        for (Entry<K, V> head : buckets) {
            for (Entry<K, V> e = head; e != null; e = e.next) action.accept(e);
        }
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public int capacity() { return buckets.length; }

    public void clear() {
        Arrays.fill(buckets, null);
        size = 0;
    }

    // ---------- internals ----------

    private int indexFor(K key, int length) {
        int h = key.hashCode();
        h ^= (h >>> 16);                       // spread the bits
        return (h & 0x7fffffff) % length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] old = buckets;
        buckets = (Entry<K, V>[]) new Entry[old.length * 2];

        for (Entry<K, V> head : old) {
            Entry<K, V> e = head;
            while (e != null) {
                Entry<K, V> next = e.next;
                int index = indexFor(e.key, buckets.length);
                e.next = buckets[index];
                buckets[index] = e;
                e = next;
            }
        }
    }
}
