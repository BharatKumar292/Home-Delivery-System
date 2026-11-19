package dsa;


import model.FoodItem;
import model.Order;
import service.Cart;
import service.CityMap;
import service.OrderDispatcher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Plain Java tests (no JUnit, no database needed).
 * Run with:  java -cp bin;src/mysql-connector-j-9.6.0.jar dsa.DsaTests
 */
public class DsaTests {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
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
        graphTests();
        dispatcherTests();
        cartTests();

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ---------------------------------------------------------------
    static void heapTests() {
        BinaryHeap<Integer> max = new BinaryHeap<>((a, b) -> Integer.compare(b, a));
        check("heap empty peek", max.peek() == null && max.isEmpty());

        Random rnd = new Random(1);
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            int v = rnd.nextInt(1000);
            values.add(v);
            max.insert(v);
        }
        Collections.sort(values, Collections.reverseOrder());
        boolean sorted = true;
        for (int expected : values) sorted &= (max.poll() == expected);
        check("heap returns biggest first (500 random)", sorted && max.isEmpty());

        BinaryHeap<Integer> h = new BinaryHeap<>(Integer::compare);
        for (int i = 10; i >= 1; i--) h.insert(i);
        int removed = h.removeIf(x -> x % 2 == 0);
        check("heap removeIf count", removed == 5 && h.size() == 5);
        check("heap removeIf keeps order", h.poll() == 1 && h.poll() == 3 && h.poll() == 5);

        // rebuild after priorities change (aging)
        int[] score = { 5, 4, 3, 2, 1 };
        BinaryHeap<Integer> aging = new BinaryHeap<>((a, b) -> Integer.compare(score[b], score[a]));
        for (int i = 0; i < 5; i++) aging.insert(i);
        score[4] = 100;                     // item 4 suddenly matters most
        aging.rebuild();
        check("heap rebuild after score change", aging.poll() == 4);

        boolean threw = false;
        try { new BinaryHeap<Integer>(Integer::compare).poll(); } catch (NoSuchElementException e) { threw = true; }
        check("heap poll on empty throws", threw);
    }

    static void queueTests() {
        LinkedQueue<String> q = new LinkedQueue<>();
        q.enqueue("a"); q.enqueue("b"); q.enqueue("c");
        check("queue FIFO", q.dequeue().equals("a") && q.peek().equals("b") && q.size() == 2);

        q.enqueue("d"); q.enqueue("e");
        LinkedQueue<String> removed = q.removeIf(s -> s.equals("c") || s.equals("e"));
        check("queue removeIf size", q.size() == 2 && removed.size() == 2);
        check("queue removeIf tail still valid", q.dequeue().equals("b") && q.dequeue().equals("d") && q.isEmpty());
        q.enqueue("x");
        check("queue reusable after empty", q.peek().equals("x"));

        boolean threw = false;
        try { new LinkedQueue<Integer>().dequeue(); } catch (NoSuchElementException e) { threw = true; }
        check("queue dequeue on empty throws", threw);
    }

    static void stackTests() {
        UndoStack<Integer> s = new UndoStack<>();
        s.push(1); s.push(2); s.push(3);
        check("stack LIFO", s.pop() == 3 && s.peek() == 2 && s.size() == 2);
        s.clear();
        check("stack clear", s.isEmpty());
        boolean threw = false;
        try { s.pop(); } catch (NoSuchElementException e) { threw = true; }
        check("stack pop on empty throws", threw);
    }

    static void hashTableTests() {
        HashTable<Integer, String> t = new HashTable<>(4);
        for (int i = 0; i < 1000; i++) t.put(i, "v" + i);
        check("hash size after 1000 puts", t.size() == 1000);
        check("hash resized", t.capacity() > 4);

        boolean all = true;
        for (int i = 0; i < 1000; i++) all &= ("v" + i).equals(t.get(i));
        check("hash get all after resize", all);

        t.put(5, "changed");
        check("hash put replaces", t.get(5).equals("changed") && t.size() == 1000);
        check("hash remove", "changed".equals(t.remove(5)) && t.get(5) == null && t.size() == 999);
        check("hash remove missing", t.remove(5) == null);

        // force collisions: keys with the same hash code
        class Bad {
            final int id;
            Bad(int id) { this.id = id; }
            @Override public int hashCode() { return 42; }
            @Override public boolean equals(Object o) { return o instanceof Bad && ((Bad) o).id == id; }
        }
        HashTable<Bad, Integer> c = new HashTable<>();
        for (int i = 0; i < 50; i++) c.put(new Bad(i), i);
        boolean ok = c.size() == 50;
        for (int i = 0; i < 50; i++) ok &= (c.get(new Bad(i)) == i);
        c.remove(new Bad(25));
        ok &= c.get(new Bad(25)) == null && c.get(new Bad(26)) == 26;
        check("hash handles collisions", ok);

        int[] count = { 0 };
        t.forEach(e -> count[0]++);
        check("hash forEach visits all", count[0] == t.size());
    }

    static void circularQueueTests() {
        CircularQueue<Integer> r = new CircularQueue<>(3);
        r.enqueue(1); r.enqueue(2); r.enqueue(3);
        check("ring dequeue", r.dequeue() == 1);
        r.enqueue(4);                                   // wraps around the array end
        check("ring wraps", r.toList().equals(Arrays.asList(2, 3, 4)));
        r.enqueue(5);                                   // full -> grows
        check("ring grows keeps order", r.toList().equals(Arrays.asList(2, 3, 4, 5)));
        check("ring remove middle", r.remove(3) && r.toList().equals(Arrays.asList(2, 4, 5)));
        check("ring remove missing", !r.remove(99));
        check("ring contains", r.contains(4) && !r.contains(3));
        while (!r.isEmpty()) r.dequeue();
        check("ring empty", r.peek() == null);

        // fair rotation: take the front rider, return him to the back
        CircularQueue<Integer> riders = new CircularQueue<>(4);
        riders.enqueue(1); riders.enqueue(2); riders.enqueue(3);
        StringBuilder order = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            int rider = riders.dequeue();
            order.append(rider);
            riders.enqueue(rider);
        }
        check("ring round robin", order.toString().equals("1231231"));
    }

    static void linkedListTests() {
        SinglyLinkedList<Integer> l = new SinglyLinkedList<>();
        l.addLast(2); l.addLast(3); l.addFirst(1);
        check("list order", l.get(0) == 1 && l.get(2) == 3 && l.size() == 3);
        check("list remove tail", l.removeFirstMatch(x -> x == 3));
        l.addLast(9);
        check("list tail valid after remove", l.get(2) == 9);
        check("list remove head", l.removeFirstMatch(x -> x == 1) && l.get(0) == 2);
        check("list find", l.find(x -> x == 9) == 9 && l.find(x -> x == 77) == null);
    }

    static void bstTests() {
        BinarySearchTree<String, Integer> t = new BinarySearchTree<>();
        String[] keys = { "pizza", "burger", "biryani", "karahi", "fries", "kheer", "cola" };
        for (int i = 0; i < keys.length; i++) t.insert(keys[i], i);

        List<String> visited = new ArrayList<>();
        t.inOrder((k, v) -> visited.add(k));
        List<String> expected = new ArrayList<>(Arrays.asList(keys));
        Collections.sort(expected);
        check("bst in-order is sorted", visited.equals(expected));
        check("bst find", t.find("karahi") == 3 && t.find("sushi") == null);

        List<String> prefix = new ArrayList<>();
        t.range("b", "b" + Character.MAX_VALUE, (k, v) -> prefix.add(k));
        check("bst prefix range", prefix.equals(Arrays.asList("biryani", "burger")));

        t.insert("karahi", 99);
        check("bst insert same key replaces", t.size() == 7 && t.find("karahi") == 99);

        check("bst remove leaf", t.remove("cola") && t.find("cola") == null);
        check("bst remove two children", t.remove("burger") && t.find("burger") == null);
        check("bst remove missing", !t.remove("nothing"));
        List<String> after = new ArrayList<>();
        t.inOrder((k, v) -> after.add(k));
        List<String> exp2 = new ArrayList<>(after);
        Collections.sort(exp2);
        check("bst still sorted after removes", after.equals(exp2) && after.size() == 5 && t.size() == 5);
    }

    static void sortTests() {
        Random rnd = new Random(7);
        boolean ok = true;
        for (int round = 0; round < 50; round++) {
            int n = rnd.nextInt(200);
            Integer[] a = new Integer[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(50);
            Integer[] m = a.clone(), q = a.clone(), ref = a.clone();
            Arrays.sort(ref);
            Sorter.mergeSort(m, Integer::compare);
            Sorter.quickSort(q, Integer::compare);
            ok &= Arrays.equals(m, ref) && Arrays.equals(q, ref);
        }
        check("mergeSort + quickSort match Arrays.sort (50 random arrays)", ok);

        Integer[] sortedInput = new Integer[1000];
        for (int i = 0; i < sortedInput.length; i++) sortedInput[i] = i;
        Integer[] copy = sortedInput.clone();
        Sorter.quickSort(copy, Integer::compare);
        check("quickSort on already sorted input", Arrays.equals(copy, sortedInput));

        // merge sort is stable
        String[] words = { "bb", "a", "cc", "d", "ee", "f" };
        Sorter.mergeSort(words, Comparator.comparingInt(String::length));
        check("mergeSort is stable", Arrays.equals(words, new String[] { "a", "d", "f", "bb", "cc", "ee" }));
    }

    static void graphTests() {
        DeliveryGraph g = new DeliveryGraph();
        for (String s : new String[] { "A", "B", "C", "D", "E" }) g.addLocation(s);
        g.addRoad("A", "B", 4);
        g.addRoad("A", "C", 1);
        g.addRoad("C", "B", 2);
        g.addRoad("B", "D", 5);
        g.addRoad("C", "D", 8);

        DeliveryGraph.Route r = g.shortestPath("A", "D");
        check("dijkstra distance (hand worked: A-C-B-D = 8)", r.isReachable() && r.getDistanceKm() == 8.0);
        check("dijkstra path", r.toString().replace(" ", "").equals("A->C->B->D"));

        check("dijkstra same node", g.shortestPath("A", "A").getDistanceKm() == 0);
        check("dijkstra unreachable node", !g.shortestPath("A", "E").isReachable());

        g.setRoadBlocked("A", "C", true);
        DeliveryGraph.Route around = g.shortestPath("A", "D");
        check("blocked road -> reroute (A-B-D = 9)", around.isReachable() && around.getDistanceKm() == 9.0);
        g.setRoadBlocked("B", "D", true);
        DeliveryGraph.Route around2 = g.shortestPath("A", "D");
        check("two blocked roads -> A-B-C-D = 14", around2.getDistanceKm() == 14.0);
        g.setRoadBlocked("C", "D", true);
        check("all roads to D blocked -> unreachable", !g.shortestPath("A", "D").isReachable());
        g.setRoadBlocked("A", "C", false);
        g.setRoadBlocked("B", "D", false);
        check("unblock restores route", g.shortestPath("A", "D").getDistanceKm() == 8.0);

        // the real city map: every area must be reachable from the hub
        DeliveryGraph city = CityMap.createDefault();
        boolean allReachable = true;
        for (String place : city.getLocations()) {
            allReachable &= city.shortestPath(CityMap.HUB, place).isReachable();
        }
        check("city map is fully connected", allReachable);
        check("city map hub->Clock Tower = 1.2", city.shortestPath(CityMap.HUB, "Clock Tower").getDistanceKm() == 1.2);
    }

    // ---------------------------------------------------------------
    private static Order order(int id, int priority, int minutesAgo) {
        return new Order(id, 1, null, LocalDateTime.now().minusMinutes(minutesAgo),
                "address", "Clock Tower", BigDecimal.ZERO, new BigDecimal("50"),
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

        // aging: a normal order that waited 12 minutes has score 1 + 12/5 = 3.4  -> promoted
        OrderDispatcher aging = new OrderDispatcher();
        aging.add(order(10, 1, 12));    // old normal order  -> becomes priority
        aging.add(order(11, 3, 0));     // fresh high order  -> score 3.0
        check("aging: 12 minute old normal order beats a fresh priority-3 order",
              aging.pollNext().getOrderId() == 10);

        OrderDispatcher young = new OrderDispatcher();
        young.add(order(20, 1, 3));     // 1 + 0.6 = 1.6 -> stays normal
        young.add(order(21, 3, 0));
        check("aging: 3 minute old normal order is NOT promoted",
              young.pollNext().getOrderId() == 21);

        // cancelling removes from the right line
        OrderDispatcher c = new OrderDispatcher();
        c.add(order(30, 1, 0)); c.add(order(31, 5, 0)); c.add(order(32, 1, 0));
        c.remove(31); c.remove(30);
        check("remove cancelled orders from both lines", c.priorityCount() == 0 && c.normalCount() == 1
              && c.peekNext().getOrderId() == 32);
    }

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
        check("cart merges same food", cart.getLines().size() == 2
              && cart.getLines().get(0).getQuantity() == 3);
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
        try { cart.add(fries, 4); } catch (IllegalArgumentException e) { threw = true; }
        check("cart refuses more than stock", threw && cart.isEmpty());
        check("cart toMap", cart.toMap().isEmpty());
    }
}
