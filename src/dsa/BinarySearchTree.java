package dsa;

import java.util.function.BiConsumer;

/**
 * Binary search tree keyed by a Comparable key.
 * Used for: the menu. In-order traversal lists food sorted by name and the
 * range search finds every item whose name starts with a typed prefix.
 *
 * insert / find / remove: average O(log n), worst case O(n)
 * (traversals use recursion)
 */
public class BinarySearchTree<K extends Comparable<K>, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> left, right;
        Node(K key, V value) { this.key = key; this.value = value; }
    }

    private Node<K, V> root;
    private int size;

    /** Inserts a new key, or replaces the value if the key already exists. */
    public void insert(K key, V value) {
        root = insert(root, key, value);
    }

    public V find(K key) {
        Node<K, V> cur = root;
        while (cur != null) {
            int c = key.compareTo(cur.key);
            if (c == 0) return cur.value;
            cur = c < 0 ? cur.left : cur.right;
        }
        return null;
    }

    public boolean remove(K key) {
        int before = size;
        root = remove(root, key);
        return size < before;
    }

    /** Visits all entries from the smallest key to the largest key. */
    public void inOrder(BiConsumer<K, V> visitor) {
        inOrder(root, visitor);
    }

    /**
     * Visits every entry whose key is between low and high (both included) in
     * sorted order. Whole subtrees outside the range are skipped.
     */
    public void range(K low, K high, BiConsumer<K, V> visitor) {
        range(root, low, high, visitor);
    }

    public int height() { return height(root); }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public void clear() {
        root = null;
        size = 0;
    }

    // ---------- recursive helpers ----------

    private Node<K, V> insert(Node<K, V> node, K key, V value) {
        if (node == null) {
            size++;
            return new Node<>(key, value);
        }
        int c = key.compareTo(node.key);
        if (c < 0) node.left = insert(node.left, key, value);
        else if (c > 0) node.right = insert(node.right, key, value);
        else node.value = value;
        return node;
    }

    private Node<K, V> remove(Node<K, V> node, K key) {
        if (node == null) return null;
        int c = key.compareTo(node.key);
        if (c < 0) {
            node.left = remove(node.left, key);
        } else if (c > 0) {
            node.right = remove(node.right, key);
        } else {
            if (node.left == null) { size--; return node.right; }
            if (node.right == null) { size--; return node.left; }
            // two children: copy the smallest node of the right subtree here, then delete it
            Node<K, V> next = node.right;
            while (next.left != null) next = next.left;
            node.key = next.key;
            node.value = next.value;
            node.right = remove(node.right, next.key);
        }
        return node;
    }

    private void inOrder(Node<K, V> node, BiConsumer<K, V> visitor) {
        if (node == null) return;
        inOrder(node.left, visitor);
        visitor.accept(node.key, node.value);
        inOrder(node.right, visitor);
    }

    private void range(Node<K, V> node, K low, K high, BiConsumer<K, V> visitor) {
        if (node == null) return;
        if (low.compareTo(node.key) < 0) range(node.left, low, high, visitor);
        if (low.compareTo(node.key) <= 0 && high.compareTo(node.key) >= 0) {
            visitor.accept(node.key, node.value);
        }
        if (high.compareTo(node.key) > 0) range(node.right, low, high, visitor);
    }

    private int height(Node<K, V> node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }
}
