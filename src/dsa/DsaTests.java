package dsa;

import model.FoodItem;
import model.Order;
import service.Cart;
import service.OrderDispatcher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class DsaTests {

    private static int passed = 0;
    private static int failed = 0;

    // prints FAIL when a check is wrong, and counts the result
    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static int asInt(Object value) {
        return ((Integer) value).intValue();
    }

    public static void main(String[] args) {
        heapTests();
        queueTests();
        stackTests();
        hashTableTests();
        circularQueueTests();
        linkedListTests();
        bstTests();
        sortTests();
        dispatcherTests();
        cartTests();

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // Small helper classes. The data structures need them to know HOW to
    // compare two values or WHICH values to remove.

    // bigger number = higher priority
    static class NumberCompare implements Comparator {
        public int compare(Object a, Object b) {
            return asInt(a) - asInt(b);
        }
    }

    // compares items by a score stored in an array (like the waiting time of an order)
    static int[] score;

    static class ScoreCompare implements Comparator {
        public int compare(Object a, Object b) {
            return score[asInt(a)] - score[asInt(b)];
        }
    }

    // shorter word first
    static class LengthCompare implements Comparator {
        public int compare(Object a, Object b) {
            return ((String) a).length() - ((String) b).length();
        }
    }

    static class IsEven implements Predicate {
        public boolean test(Object x) {
            return asInt(x) % 2 == 0;
        }
    }

    static class IsNumber implements Predicate {
        private int number;

        IsNumber(int number) {
            this.number = number;
        }

        public boolean test(Object x) {
            return asInt(x) == number;
        }
    }

    static class IsOneOfTwoWords implements Predicate {
        private String first;
        private String second;

        IsOneOfTwoWords(String first, String second) {
            this.first = first;
            this.second = second;
        }

        public boolean test(Object x) {
            return x.equals(first) || x.equals(second);
        }
    }

    // collects the keys that the tree visits
    static class KeyCollector implements BiConsumer {
        List keys = new ArrayList();

        public void accept(Object key, Object value) {
            keys.add(key);
        }
    }

    // counts how many entries the hash table visits
    static class Counter implements Consumer {
        int count = 0;

        public void accept(Object entry) {
            count++;
        }
    }

    // two Bad objects always have the same hash code, so they collide in the hash table
    static class Bad {
        int id;

        Bad(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Bad)) {
                return false;
            }
            return ((Bad) other).id == id;
        }
    }

    // Max heap
    static void heapTests() {
        MaxHeap heap = new MaxHeap(new NumberCompare());
        check("heap empty peek", heap.peek() == null && heap.isEmpty());

        // put 500 random numbers in and take them out again
        Random random = new Random(1);
        int[] values = new int[500];
        for (int i = 0; i < 500; i++) {
            values[i] = random.nextInt(1000);
            heap.insert(values[i]);
        }
        Arrays.sort(values);                       // smallest ... biggest

        boolean sorted = true;
        for (int i = 499; i >= 0; i--) {           // the heap must give the biggest first
            if (asInt(heap.extractMax()) != values[i]) {
                sorted = false;
            }
        }
        check("heap returns biggest first (500 random)", sorted && heap.isEmpty());

        MaxHeap h = new MaxHeap(new NumberCompare());
        for (int i = 1; i <= 10; i++) {
            h.insert(i);
        }
        check("heap peek is the maximum", asInt(h.peek()) == 10);

        int removed = h.removeIf(new IsEven());
        check("heap removeIf count", removed == 5 && h.size() == 5);
        check("heap removeIf keeps order",
              asInt(h.extractMax()) == 9 && asInt(h.extractMax()) == 7 && asInt(h.extractMax()) == 5);

        check("heap toSortedList (best first, heap unchanged)",
              h.toSortedList().equals(Arrays.asList(3, 1)) && h.size() == 2);

        // aging: the priority of waiting items changes, so the heap is rebuilt
        score = new int[] { 1, 2, 3, 4, 5 };
        MaxHeap aging = new MaxHeap(new ScoreCompare());
        for (int i = 0; i < 5; i++) {
            aging.insert(i);
        }
        score[0] = 100;                            // item 0 suddenly matters most
        aging.rebuild();
        check("heap rebuild after score change", asInt(aging.extractMax()) == 0);

        boolean threw = false;
        try {
            new MaxHeap(new NumberCompare()).extractMax();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        check("heap extractMax on empty throws", threw);
    }

    // Linked queue (FIFO)
    static void queueTests() {
        LinkedQueue q = new LinkedQueue();
        q.enqueue("a");
        q.enqueue("b");
        q.enqueue("c");
        check("queue FIFO", q.dequeue().equals("a") && q.peek().equals("b") && q.size() == 2);

        q.enqueue("d");
        q.enqueue("e");
        LinkedQueue removed = q.removeIf(new IsOneOfTwoWords("c", "e"));
        check("queue removeIf size", q.size() == 2 && removed.size() == 2);
        check("queue removeIf tail still valid",
              q.dequeue().equals("b") && q.dequeue().equals("d") && q.isEmpty());

        q.enqueue("x");
        check("queue reusable after empty", q.peek().equals("x"));

        boolean threw = false;
        try {
            new LinkedQueue().dequeue();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        check("queue dequeue on empty throws", threw);
    }

    // Stack
    static void stackTests() {
        UndoStack s = new UndoStack();
        s.push(1);
        s.push(2);
        s.push(3);
        check("stack LIFO", asInt(s.pop()) == 3 && asInt(s.peek()) == 2 && s.size() == 2);

        s.clear();
        check("stack clear", s.isEmpty());

        boolean threw = false;
        try {
            s.pop();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        check("stack pop on empty throws", threw);
    }

    // Hash table
    static void hashTableTests() {
        HashTable t = new HashTable(4);
        for (int i = 0; i < 1000; i++) {
            t.put(i, "v" + i);
        }
        check("hash size after 1000 puts", t.size() == 1000);
        check("hash resized", t.capacity() > 4);

        boolean all = true;
        for (int i = 0; i < 1000; i++) {
            if (!("v" + i).equals(t.get(i))) {
                all = false;
            }
        }
        check("hash get all after resize", all);

        t.put(5, "changed");
        check("hash put replaces", t.get(5).equals("changed") && t.size() == 1000);
        check("hash remove", "changed".equals(t.remove(5)) && t.get(5) == null && t.size() == 999);
        check("hash remove missing", t.remove(5) == null);

        // 50 keys with the same hash code, so they all land in one chain
        HashTable c = new HashTable();
        for (int i = 0; i < 50; i++) {
            c.put(new Bad(i), i);
        }
        boolean ok = c.size() == 50;
        for (int i = 0; i < 50; i++) {
            if (asInt(c.get(new Bad(i))) != i) {
                ok = false;
            }
        }
        c.remove(new Bad(25));
        ok = ok && c.get(new Bad(25)) == null && asInt(c.get(new Bad(26))) == 26;
        check("hash handles collisions", ok);

        Counter counter = new Counter();
        t.forEach(counter);
        check("hash forEach visits all", counter.count == t.size());
    }

    // Circular queue (riders)
    static void circularQueueTests() {
        CircularQueue r = new CircularQueue(3);
        r.enqueue(1);
        r.enqueue(2);
        r.enqueue(3);
        check("ring dequeue", asInt(r.dequeue()) == 1);

        r.enqueue(4);                              // goes around the end of the array
        check("ring wraps", r.toList().equals(Arrays.asList(2, 3, 4)));

        r.enqueue(5);                              // the ring was full, so it grows
        check("ring grows keeps order", r.toList().equals(Arrays.asList(2, 3, 4, 5)));
        check("ring remove middle", r.remove(3) && r.toList().equals(Arrays.asList(2, 4, 5)));
        check("ring remove missing", !r.remove(99));
        check("ring contains", r.contains(4) && !r.contains(3));

        while (!r.isEmpty()) {
            r.dequeue();
        }
        check("ring empty", r.peek() == null);

        // fair turns: take the rider at the front and send him to the back
        CircularQueue riders = new CircularQueue(4);
        riders.enqueue(1);
        riders.enqueue(2);
        riders.enqueue(3);
        String order = "";
        for (int i = 0; i < 7; i++) {
            int rider = asInt(riders.dequeue());
            order = order + rider;
            riders.enqueue(rider);
        }
        check("ring round robin", order.equals("1231231"));
    }

    // Linked list
    static void linkedListTests() {
        SinglyLinkedList l = new SinglyLinkedList();
        l.addLast(2);
        l.addLast(3);
        l.addFirst(1);
        check("list order", asInt(l.get(0)) == 1 && asInt(l.get(2)) == 3 && l.size() == 3);

        check("list remove tail", l.removeFirstMatch(new IsNumber(3)));
        l.addLast(9);
        check("list tail valid after remove", asInt(l.get(2)) == 9);
        check("list remove head", l.removeFirstMatch(new IsNumber(1)) && asInt(l.get(0)) == 2);
        check("list find", asInt(l.find(new IsNumber(9))) == 9 && l.find(new IsNumber(77)) == null);
    }

    // Binary search tree (menu)
    static void bstTests() {
        BinarySearchTree t = new BinarySearchTree();
        String[] keys = { "pizza", "burger", "biryani", "karahi", "fries", "kheer", "cola" };
        for (int i = 0; i < keys.length; i++) {
            t.insert(keys[i], i);
        }

        // in-order visit must give the names in alphabetical order
        KeyCollector visited = new KeyCollector();
        t.inOrder(visited);
        String[] alphabetical = keys.clone();
        Arrays.sort(alphabetical);
        check("bst in-order is sorted", visited.keys.equals(Arrays.asList(alphabetical)));
        check("bst find", asInt(t.find("karahi")) == 3 && t.find("sushi") == null);

        // all names that start with "b"
        KeyCollector prefix = new KeyCollector();
        t.range("b", "b" + Character.MAX_VALUE, prefix);
        check("bst prefix range", prefix.keys.equals(Arrays.asList("biryani", "burger")));

        t.insert("karahi", 99);
        check("bst insert same key replaces", t.size() == 7 && asInt(t.find("karahi")) == 99);

        check("bst remove leaf", t.remove("cola") && t.find("cola") == null);
        check("bst remove two children", t.remove("burger") && t.find("burger") == null);
        check("bst remove missing", !t.remove("nothing"));

        KeyCollector after = new KeyCollector();
        t.inOrder(after);
        String[] remaining = (String[]) after.keys.toArray(new String[0]);
        String[] remainingSorted = remaining.clone();
        Arrays.sort(remainingSorted);
        check("bst still sorted after removes",
              Arrays.equals(remaining, remainingSorted) && remaining.length == 5 && t.size() == 5);
    }

    // Sorting
    static void sortTests() {
        Random random = new Random(7);
        boolean ok = true;
        for (int round = 0; round < 50; round++) {
            int n = random.nextInt(200);
            Integer[] a = new Integer[n];
            for (int i = 0; i < n; i++) {
                a[i] = random.nextInt(50);
            }
            Integer[] merge = a.clone();
            Integer[] quick = a.clone();
            Integer[] expected = a.clone();

            Arrays.sort(expected);                 // Java's own sort, only to compare
            Sorter.mergeSort(merge, new NumberCompare());
            Sorter.quickSort(quick, new NumberCompare());
            if (!Arrays.equals(merge, expected) || !Arrays.equals(quick, expected)) {
                ok = false;
            }
        }
        check("mergeSort + quickSort match Arrays.sort (50 random arrays)", ok);

        Integer[] sortedInput = new Integer[1000];
        for (int i = 0; i < sortedInput.length; i++) {
            sortedInput[i] = i;
        }
        Integer[] copy = sortedInput.clone();
        Sorter.quickSort(copy, new NumberCompare());
        check("quickSort on already sorted input", Arrays.equals(copy, sortedInput));

        // merge sort is stable: words with the same length stay in their old order
        String[] words = { "bb", "a", "cc", "d", "ee", "f" };
        Sorter.mergeSort(words, new LengthCompare());
        check("mergeSort is stable",
              Arrays.equals(words, new String[] { "a", "d", "f", "bb", "cc", "ee" }));
    }

    // Order dispatcher (heap + FIFO queue + aging)
    private static Order order(int id, int priority, int minutesAgo) {
        return new Order(id, 1, null, LocalDateTime.now().minusMinutes(minutesAgo),
                "address", BigDecimal.ZERO, new BigDecimal("50"),
                new BigDecimal("50"), priority, "PENDING");
    }

    static void dispatcherTests() {
        OrderDispatcher d = new OrderDispatcher();
        d.add(order(1, 1, 0));      // normal
        d.add(order(2, 1, 0));      // normal
        d.add(order(3, 5, 0));      // express
        d.add(order(4, 3, 0));      // high
        check("express goes to the heap, normal to the FIFO",
              d.priorityCount() == 2 && d.normalCount() == 2);

        check("dispatch: express (5) first", d.pollNext().getOrderId() == 3);
        check("dispatch: then high (3)", d.pollNext().getOrderId() == 4);
        check("dispatch: normal orders in FIFO order", d.pollNext().getOrderId() == 1);
        check("dispatch: last normal", d.pollNext().getOrderId() == 2);
        check("dispatch: empty gives null", d.pollNext() == null && d.isEmpty());

        // aging: a normal order that waited 12 minutes has score 1 + 12/5 = 3.4, so it is promoted
        OrderDispatcher aging = new OrderDispatcher();
        aging.add(order(10, 1, 12));    // old normal order
        aging.add(order(11, 3, 0));     // fresh high order, score 3.0
        check("aging: 12 minute old normal order beats a fresh priority-3 order",
              aging.pollNext().getOrderId() == 10);

        OrderDispatcher young = new OrderDispatcher();
        young.add(order(20, 1, 3));     // 1 + 0.6 = 1.6, stays in the normal queue
        young.add(order(21, 3, 0));
        check("aging: 3 minute old normal order is NOT promoted",
              young.pollNext().getOrderId() == 21);

        // a cancelled order must leave the line it is in
        OrderDispatcher c = new OrderDispatcher();
        c.add(order(30, 1, 0));
        c.add(order(31, 5, 0));
        c.add(order(32, 1, 0));
        c.remove(31);
        c.remove(30);
        check("remove cancelled orders from both lines",
              c.priorityCount() == 0 && c.normalCount() == 1 && c.peekNext().getOrderId() == 32);
    }

    // Cart (linked list + undo stack)
    private static FoodItem food(int id, String name, String price, int stock) {
        return new FoodItem(id, name, 1, "", new BigDecimal(price), stock, true);
    }

    static void cartTests() {
        Cart cart = new Cart();
        FoodItem burger = food(1, "Burger", "450", 10);
        FoodItem fries = food(2, "Fries", "200", 3);

        cart.add(burger, 2);
        cart.add(fries, 1);
        cart.add(burger, 1);
        check("cart merges same food",
              cart.getLines().size() == 2 && cart.getLines().get(0).getQuantity() == 3);
        check("cart subtotal", cart.getSubtotal().compareTo(new BigDecimal("1550")) == 0);

        check("undo add burger", cart.undo() && cart.getLines().get(0).getQuantity() == 2);
        check("undo add fries removes the line", cart.undo() && cart.getLines().size() == 1);

        cart.change(burger, 5);
        cart.remove(burger);
        check("remove empties cart", cart.isEmpty());
        check("undo remove brings it back with old quantity",
              cart.undo() && cart.getLines().get(0).getQuantity() == 5);
        check("undo change 2 -> 5 goes back to 2",
              cart.undo() && cart.getLines().get(0).getQuantity() == 2);
        check("undo first add empties cart", cart.undo() && cart.isEmpty());
        check("nothing left to undo", !cart.undo() && !cart.canUndo());

        boolean threw = false;
        try {
            cart.add(fries, 4);                    // only 3 in stock
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("cart refuses more than stock", threw && cart.isEmpty());
        check("cart toMap", cart.toMap().isEmpty());
    }
}