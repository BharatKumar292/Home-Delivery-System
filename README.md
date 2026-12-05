<div align="center">

# 🛵 Home Delivery System

**A Java desktop application where every important decision is made by a data structure we wrote ourselves.**

![Java](https://img.shields.io/badge/Java-17%2B-E85D04?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-2B2D42)
![MySQL](https://img.shields.io/badge/MySQL-8.0.16%2B-1A73E8?logo=mysql&logoColor=white)
![Tests](https://img.shields.io/badge/tests-68%20passing-2E9E5B)
![Course](https://img.shields.io/badge/course-DSA-7B4DD6)

*Customers order food, the admin dispatches orders, riders deliver them.*

[Features](#-features) · [Data structures](#-data-structures-used) · [Getting started](#-getting-started) · [How to use](#-how-to-use-the-program) · [Tests](#-tests) · [Troubleshooting](#-troubleshooting)

</div>

---

## 📖 About

Online food delivery looks simple from the outside: a customer orders and a rider delivers. Behind it, the system must decide **which order goes first, which rider gets it, and how to find any order again quickly**. These are exactly the problems that data structures solve.

This project is a complete delivery system with three users (Customer, Admin, Rider). The core data structures are **written from scratch in the `dsa` package**. We did not use `PriorityQueue`, `HashMap`, `Stack` or `Collections.sort` for the logic. Every structure answers a real question in the system, so each choice can be explained.

> **Academic project:** Data Structures and Algorithms, Department of Computer Science, Sukkur IBA University.

---

## ✨ Features

| Role | What it can do |
|---|---|
| **Customer** | Register and log in with a phone number, browse the menu with food pictures, search by the first letters of a name, filter by category, build a cart, **undo** the last cart action, choose Normal / High / Express delivery, place an order, **track** it, view the status history, and cancel it before dispatch. |
| **Admin** | See live statistics and both waiting lines, **dispatch** the next order, reject an order, add and update food and categories, add riders and set them on or off duty, view four sorted reports, and read the full status history of any order. |
| **Rider** | See the orders assigned to him, mark an order **Picked up**, **Delivered** or **Delivery failed**, and return to the back of the rider queue. |

Also included: five colour themes, striped tables with colour-coded status, and a picture for every food (your own photo, or a drawing made by the program).

---

## 🧠 Data structures used

All of these are in [`src/dsa`](src/dsa) and contain no domain code, so each one can be tested alone.

| Structure | Class | Where it is used in the project | Time |
|---|---|---|---|
| **Linked queue (FIFO)** | `LinkedQueue` | Normal orders, served first come first served | enqueue / dequeue O(1) |
| **Max-heap (priority queue)** | `MaxHeap` | Express and aged orders. The order with the highest score is always dispatched first | insert / extractMax O(log n), peek O(1), rebuild O(n) |
| **Stack** | `UndoStack` | "Undo" in the cart: the last action is undone first | push / pop O(1) |
| **Hash table (chaining)** | `HashTable` | Finding an order by its ID for tracking. Doubles in size at load factor 0.75. Also counts items in reports | average O(1) |
| **Circular queue** | `CircularQueue` | Free riders in a ring. After a delivery the rider goes to the back, so work is shared fairly | O(1) |
| **Binary search tree** | `BinarySearchTree` | The menu, shown sorted by name. Range search finds all names starting with the typed letters | average O(log n) |
| **Linked list** | `SinglyLinkedList` | The lines of the cart | addLast O(1) |
| **Merge sort / quick sort** | `Sorter` | Reports: sales by amount, popular items, rider performance | O(n log n) |

Recursion is used in the tree operations, in merge sort and in quick sort.

### ⏱ How aging works

If only the heap decided, a normal order could wait forever behind express orders. So every waiting order gets a score:

```
score = priority + minutes waited / 5
```

A normal order waits in the FIFO queue. When its score reaches **3** it moves into the max-heap (a normal order with priority 1 is promoted after 10 minutes). Scores change with time, so the heap is rebuilt (bottom-up heapify) before every dispatch.

### 🔁 What happens when the admin presses *Dispatch next order*

1. Aging is applied, then the next order is chosen: the max-heap first, then the FIFO queue.
2. The next free rider is taken from the front of the rider ring.
3. The database is updated in one transaction (status `CONFIRMED` then `ASSIGNED`, rider saved on the order, rider marked busy).
4. Only after the database accepts it, the order and the rider are removed from the in-memory structures.

---

## 🏗 Architecture

The code is split in layers and each layer has one job. Screens never touch the database.

```mermaid
flowchart LR
    UI["Screens<br/>admin · customer · rider · ui"] --> SV["service<br/>rules and flow"]
    SV --> DS["dsa<br/>our own data structures"]
    SV --> DAO["dao<br/>JDBC and SQL"]
    DAO --> DB[("MySQL")]
    SV -.-> M["model<br/>data classes"]
```

| Package | Job |
|---|---|
| `dsa` | Our own data structures and algorithms. |
| `model` | Plain data classes: `Customer`, `Category`, `FoodItem`, `Order`, `OrderItem`, `OrderStatusHistory`, `Rider`. `Order` also holds the allowed status changes. |
| `dao` | All the SQL, one class per table, using `PreparedStatement`. `OrderDAO` saves an order, its items, the stock and the history in **one transaction**. |
| `database` | `DBConnection`. Reads the MySQL settings from `config.properties`, so no password is written in the code. |
| `service` | The rules: `OrderDispatcher` (queues and aging), `DeliveryService` (main flow), `RiderService`, `MenuService`, `Cart`, `OrderService`, `CustomerService`, `ReportService`, `AppContext`. |
| `customer`, `admin`, `rider` | The three Swing windows. |
| `ui` | Shared screen helpers (`UI`) and the food pictures (`FoodImages`). |

### Order life cycle

```mermaid
flowchart LR
    A[PENDING] --> B[CONFIRMED] --> C[ASSIGNED] --> D[OUT_FOR_DELIVERY] --> E[DELIVERED]
    A -.-> X[CANCELLED / REJECTED]
    B -.-> X
    C -.-> F[DELIVERY_FAILED]
    D -.-> F
```

The allowed changes are checked in one place (`Order.isValidTransition`), so an order cannot jump from `PENDING` straight to `DELIVERED`. The schema also allows `PREPARING` and `READY`, but the screens do not use them. Cancelling or rejecting an order gives its stock back.

---

## 🗄 Database

Database name: `home_delivery_db`. Seven tables:

```mermaid
erDiagram
    CUSTOMERS ||--o{ ORDERS : places
    RIDERS |o--o{ ORDERS : delivers
    ORDERS ||--|{ ORDER_ITEMS : contains
    FOOD_ITEMS ||--o{ ORDER_ITEMS : "ordered as"
    CATEGORIES ||--o{ FOOD_ITEMS : groups
    ORDERS ||--o{ ORDER_STATUS_HISTORY : logs
```

| Table | Purpose |
|---|---|
| `customers` | Name, phone (unique), email (unique, optional), address |
| `categories` | Food categories |
| `food_items` | Menu items with price, stock and availability |
| `riders` | Rider data, availability and number of active deliveries |
| `orders` | One row per order: customer, rider (empty until dispatch), address, subtotal, delivery fee, total, priority 1 to 5, status |
| `order_items` | The lines of an order. Food name and price are saved at order time, so an old order never changes when the menu price changes |
| `order_status_history` | Every status change with time and who made it (customer, admin, rider) |

`CHECK` constraints reject wrong data, for example a negative price, a total that does not equal subtotal plus delivery fee, or an unknown status. Foreign keys keep the tables connected.

---

## 📁 Project structure

```
Home-Delivery-System/
├── README.md
├── .gitignore
├── database/
│   ├── schema.sql              # creates the database and the 7 tables
│   └── sample_data.sql         # optional sample food, riders and a demo customer
└── src/
    ├── Main.java               # starting point (launcher)
    ├── mysql-connector-j-9.6.0.jar
    ├── config.properties       # YOUR settings (you create it, never uploaded)
    ├── admin/                  # AdminDashboard
    ├── customer/               # CustomerDashboard
    ├── rider/                  # RiderDashboard
    ├── dao/                    # database access (JDBC)
    ├── database/               # DBConnection
    ├── dsa/                    # our data structures + DsaTests
    ├── model/                  # data classes
    ├── service/                # business rules
    ├── ui/                     # UI helpers + FoodImages
    └── images/                 # optional food photos
```

---

## 🚀 Getting started

### Requirements

- **Java JDK 17 or newer** (check with `javac -version`)
- **MySQL 8.0.16 or newer** (older versions ignore `CHECK` constraints)
- MySQL Workbench or the `mysql` command line

### 1. Create the database

Start MySQL, then run the two SQL files in this order:

1. `database/schema.sql` creates the database and the tables.
2. `database/sample_data.sql` (optional) adds 5 categories, 14 foods, 4 riders and a demo customer.

Run each file **once**. To start again from zero, run `DROP DATABASE home_delivery_db;` first and repeat.

From the command line:

```
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

### 2. Add your MySQL settings

Create a file named **`config.properties`** inside the **`src`** folder:

```properties
db.url=jdbc:mysql://localhost:3306/home_delivery_db?useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
admin.password=admin123
```

> 🔒 This file is listed in `.gitignore`, so your password is never uploaded. Never commit it.

### 3. Compile and run

Open a terminal **inside the `src` folder**. (On Windows: open `src` in File Explorer, click the address bar, type `cmd` and press Enter.)

**Windows (CMD)**

```
del /s /q *.class
javac Main.java
java -cp ".;mysql-connector-j-9.6.0.jar" Main
```

**Windows (PowerShell)**

```
Get-ChildItem -Recurse -Filter *.class | Remove-Item
javac Main.java
java -cp ".;mysql-connector-j-9.6.0.jar" Main
```

**Linux / macOS**

```
find . -name "*.class" -delete
javac Main.java
java -cp ".:mysql-connector-j-9.6.0.jar" Main
```

The first command deletes old compiled files, the second compiles the project, the third starts it. If `javac` prints nothing, the compile worked.

**VS Code:** open the project folder, add `src/mysql-connector-j-9.6.0.jar` under *Java Projects → Referenced Libraries*, open `src/Main.java` and click **Run**.

> Always open the Customer, Admin and Rider windows **from the same launcher**. The waiting lines live in memory and are shared by the three windows, so three separate runs would not see each other.

---

## 🖥 How to use the program

A launcher opens with three cards and a **colour theme** setting.

| Window | Login |
|---|---|
| **Customer** | Phone number `03001234567` (demo customer from the sample data), or create a new account |
| **Admin** | Password `admin123` (the value of `admin.password` in `config.properties`) |
| **Rider** | No password. Choose a rider from the list |

### Quick demo (about 2 minutes)

1. **Customer:** log in, type `ch` in the search box, add *Chicken Biryani*, add a drink, press **Undo**, then place one **Normal** order. Add food again and place one **Express** order.
2. **Admin → Orders and Dispatch:** the Express order is in the *priority queue* (max-heap) and the Normal order in the *normal queue* (FIFO). Press **Dispatch next order**. The Express order goes first, even though it came last.
3. **Admin → Riders:** the assigned rider has left the ring; the other riders are waiting for their turn.
4. **Rider:** choose the rider, press **Picked up**, then **Delivered**. The rider returns to the back of the ring.
5. **Customer → My Orders:** enter the order number and press **Track** to see the status history.
6. **Admin → Reports:** see sorted sales, popular items and rider performance. **Order History** shows every status change of one order.

### Delivery speeds

| Speed | Priority | Delivery fee |
|---|---|---|
| Normal | 1 | Rs. 50 |
| High | 3 | Rs. 75 |
| Express | 5 | Rs. 100 |

Priority 3 or more is treated as an express order and goes straight into the max-heap.

---

## 🖼 Food pictures

Every food shows a picture on the launcher and in the customer menu.

- If a photo exists in `src/images/` with the food name, it is used. Examples: `zinger-burger.jpg`, `chicken-biryani.png`, `kheer.jpg`.
- Capital letters, spaces and `-` or `_` do not matter. The extension can be `.png`, `.jpg`, `.jpeg`, `.gif` or `.bmp`. One or two wrong letters in the name are accepted.
- The photo is cropped to a square from the middle.
- If there is no photo, the program draws a picture (burger, pizza, plate, drink or dessert).
- `.webp` is not supported. Convert it to JPG or PNG first.

Restart the program after adding photos.

---

## 🧪 Tests

`src/dsa/DsaTests.java` runs **68 automatic checks**. It needs no database. It tests the max-heap on 500 random numbers, the hash table with forced collisions and resizing, the circular queue when it wraps around the array, the binary search tree after removing nodes, both sorting methods against `Arrays.sort`, the aging rule, and the cart undo.

From the project folder:

```
javac -sourcepath src -d out src\dsa\DsaTests.java
java -cp out dsa.DsaTests
```

On Linux or macOS use `/` instead of `\`. The last line printed is `Passed: 68   Failed: 0`.

The database part and the screens were tested by running the program by hand.

---

## 🛠 Troubleshooting

| Problem | What to do |
|---|---|
| **"Could not start the system"** | MySQL is not running, `schema.sql` was not run, or the password in `src/config.properties` is wrong. The message shows the exact reason. |
| **`javac` is not recognized** | The JDK is not installed or not in PATH. Check with `javac -version`. |
| **"No suitable driver"** | The MySQL jar is missing from the classpath. Use the full `java -cp ...` command above, and keep the jar in `src`. |
| **`NoClassDefFoundError`** (for example `Cart$Line`) | Old compiled files are mixed with new ones. Delete all `.class` files and compile again. |
| **Config file not found** | Start the program from the `src` folder (or the project folder). The file must be `src/config.properties`. |
| **A food has no photo** | Check the file name and that it is inside `src/images/`, then restart. |
| **Run button missing in VS Code** | Install the *Extension Pack for Java*. |

---

## ⚠️ Limitations and future work

- The waiting lines are kept in memory and are rebuilt from the database each time the program starts.
- There are no payments, no map and no live tracking of riders. The next free rider in the ring gets the next order.
- Database calls run on the Swing thread, which is fine for a small demo.

**Ideas for later:** a map with shortest routes, several restaurants, one rider carrying more than one order, and a login with passwords for customers.

---

## 👥 Team

| Name | Roll number | GitHub |
|---|---|---|
| *Member 1* | [@BharatKumar292](https://github.com/) |
| *Member 2* | [@Wadhoo-Mal](https://github.com/) |

**Course:** Data Structure and Algorithms · **Instructor:** Dr. Faheem Akhtar Rajputt
**Department of Computer Science, Sukkur IBA University**

---

<div align="center">

Built with Java, Swing and MySQL · Every data structure written by hand ❤️

</div>