# Home Delivery System

Data Structures and Algorithms semester project (Java, Swing, MySQL/JDBC).
Customers order food, the admin dispatches orders, riders deliver them.
**Every important decision in the system is made by a data structure that we wrote ourselves** (package `dsa`).

## Where each data structure is used

| Data structure | Class | Used for | Complexity |
|---|---|---|---|
| Linked queue (FIFO) | `LinkedQueue` | Normal orders, first come first served | enqueue/dequeue O(1) |
| Binary heap (max-heap) | `BinaryHeap` via `OrderDispatcher` | Express and aged orders are served first | insert/poll O(log n), rebuild O(n) |
| Stack | `UndoStack` | "Undo last cart action" | push/pop O(1) |
| Hash table (chaining, resizing) | `HashTable` | Find an order by ID instantly; counting in reports | average O(1) |
| Circular queue (ring array) | `CircularQueue` via `RiderService` | Fair round-robin rider assignment | O(1) |
| Graph (adjacency list) + Dijkstra | `DeliveryGraph` | Shortest route hub -> customer, blocked roads | O((V+E) log V) |
| Binary search tree | `BinarySearchTree` via `MenuService` | Menu sorted by name, search by prefix | average O(log n) |
| Linked list | `SinglyLinkedList` | The cart lines, the route | add last O(1) |
| Merge sort / quick sort | `Sorter` via `ReportService` | Reports | O(n log n) |
| Recursion | BST traversals, sorting | | |

`BinaryHeap` is used twice: as a max-heap for orders and as a min-heap inside Dijkstra.

### Aging (no order waits forever)
`score = priority + minutes waiting / 5`. A normal order moves from the FIFO queue
into the heap when its score reaches 3 (a priority-1 order after 10 minutes).
The heap is rebuilt (heapify) before each dispatch because scores change with time.

### Order life cycle
`PENDING -> CONFIRMED -> ASSIGNED -> OUT_FOR_DELIVERY -> DELIVERED`
(or `REJECTED`, `CANCELLED`, `DELIVERY_FAILED`). The allowed changes are checked in
`Order.isValidTransition`; the database also records every change in `order_status_history`.

## Layers

```
ui / customer / admin / rider  (Swing)   -> only call services
service                                  -> rules; connects data structures to the database
dsa                                      -> our own data structures (no database, no domain code)
dao + database                           -> JDBC / MySQL
model                                    -> plain data classes
```

## How to run

1. Install **Java 17+** and **MySQL 8.0.16+**.
2. Run `database/schema.sql` in MySQL (Workbench or `mysql -u root -p < database/schema.sql`). It is your
   original schema, unchanged. Then optionally run `database/sample_data.sql` for sample food, riders and a
   demo customer (run it once only).
3. Copy `src/config.example.properties` to `src/config.properties` and enter your MySQL password
   (and, if you want, a different admin password).
4. Compile and start (from the project folder):
   * Windows: `dir /s /b src\*.java > sources.txt` then
     `javac -cp src\mysql-connector-j-9.6.0.jar -d bin @sources.txt` then
     `java -cp "bin;src\mysql-connector-j-9.6.0.jar" Main`
   * Linux / Mac: `javac -cp src/mysql-connector-j-9.6.0.jar -d bin $(find src -name "*.java")` then
     `java -cp "bin:src/mysql-connector-j-9.6.0.jar" Main`
   * VS Code: open this folder, add the jar under *Java Projects -> Referenced Libraries*, run `Main.java`.
5. In the launcher open **Customer**, **Admin** and **Rider** windows. Keep them in the same program:
   the queues live in memory and are shared by the three windows.

Demo logins: customer phone `03001234567`, admin password `admin123` (from `src/config.properties`).

## Dashboard design
* Launcher with Customer / Admin / Rider cards and a **Colour theme** setting (Sunset Orange, Ocean Blue,
  Forest Green, Royal Purple, Ruby Red). The theme applies to windows opened after you change it.
* Admin dashboard has live stat cards (express waiting, normal waiting, free riders, orders in progress).
* Tables have a coloured header, striped rows, and coloured status / priority / on-duty cells.

## Food pictures
The launcher and the customer menu show a picture for every food. By default the program draws one
(burger, pizza, plate, drink, dessert). To use real photos put them in `src/images/` named like the food
(`zinger-burger.jpg`, `chicken-biryani.png`). See `src/images/README.txt`.

## Try this demo (good for the viva)
1. Customer: log in, add food, **Undo** a change, place one *Normal* and one *Express* order.
2. Admin -> *Orders & Dispatch*: the express order is in the heap, the normal one in the FIFO queue.
   Press **Dispatch next order**: the express order goes first. See the rider and the route.
3. Admin -> *Roads & Routes*: block a road and find the route again - Dijkstra goes around it.
4. Rider: choose the rider, press **Picked up**, then **Delivered**. The rider returns to the back of the ring.
5. Admin -> *Reports*: sorted sales, popular items, rider performance.

## Tests
`src/dsa/DsaTests.java` tests the heap, queue, stack, hash table (forced collisions, resizing), circular
wrap-around, BST, sorting against `Arrays.sort`, Dijkstra against hand-worked paths and blocked roads,
aging and cart undo. No database needed. After compiling:
`java -cp "bin;src\mysql-connector-j-9.6.0.jar" dsa.DsaTests` (use `:` instead of `;` on Linux/Mac).

## Limitations
* The city map is a small sample map of Sukkur with approximate distances (`CityMap.java`), not GPS data.
* The `orders` table has no area column (schema kept as you designed it), so the delivery area is saved at the start of `delivery_address` as `[Area] address`.
* Queues are kept in memory and rebuilt from the database when the program starts.
* If one waiting order has no open road to its area, dispatch reports it; unblock the road first.
* No payments or live rider tracking. Database calls run on the Swing thread (fine for a small demo).
