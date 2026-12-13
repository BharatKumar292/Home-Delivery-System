<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0B132B,100:F5B700&height=230&section=header&text=Home%20Delivery%20System&fontSize=52&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=Every%20decision%20is%20made%20by%20a%20data%20structure%20we%20wrote%20ourselves&descSize=17&descAlignY=60" alt="Home Delivery System banner" width="100%"/>

<a href="https://github.com/BharatKumar292/Home-Delivery-System">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=21&duration=3200&pause=900&color=F5B700&center=true&vCenter=true&width=720&lines=Customers+order+food+%F0%9F%8D%94;Admin+dispatches+with+a+max-heap+%E2%9A%A1;Riders+take+turns+in+a+circular+queue+%F0%9F%9B%B5;Orders+are+found+instantly+with+a+hash+table+%F0%9F%94%8D" alt="Typing animation" />
</a>

<br/>

![Java](https://img.shields.io/badge/Java-17+-F5B700?style=for-the-badge&logo=openjdk&logoColor=white&labelColor=0B132B)
![MySQL](https://img.shields.io/badge/MySQL-8.0.16+-F5B700?style=for-the-badge&logo=mysql&logoColor=white&labelColor=0B132B)
![Swing](https://img.shields.io/badge/GUI-Swing-F5B700?style=for-the-badge&labelColor=0B132B)
![Tests](https://img.shields.io/badge/tests-68%20passing-2E9E5B?style=for-the-badge&labelColor=0B132B)

<br/>

[![Features](https://img.shields.io/badge/Features-0B132B?style=flat-square)](#features)
[![Data Structures](https://img.shields.io/badge/Data%20Structures-0B132B?style=flat-square)](#data-structures)
[![Architecture](https://img.shields.io/badge/Architecture-0B132B?style=flat-square)](#architecture)
[![Database](https://img.shields.io/badge/Database-0B132B?style=flat-square)](#database)
[![Get Started](https://img.shields.io/badge/Get%20Started-F5B700?style=flat-square&labelColor=F5B700&color=F5B700)](#getting-started)
[![Demo](https://img.shields.io/badge/Demo-0B132B?style=flat-square)](#demo)
[![Tests](https://img.shields.io/badge/Tests-0B132B?style=flat-square)](#tests)
[![Help](https://img.shields.io/badge/Troubleshooting-0B132B?style=flat-square)](#troubleshooting)

</div>

<br/>

<table align="center">
  <tr>
    <td align="center" width="170"><h1>8</h1><sub><b>DATA STRUCTURES</b><br/>written by hand</sub></td>
    <td align="center" width="170"><h1>3</h1><sub><b>USER ROLES</b><br/>customer · admin · rider</sub></td>
    <td align="center" width="170"><h1>7</h1><sub><b>DATABASE TABLES</b><br/>MySQL + JDBC</sub></td>
    <td align="center" width="170"><h1>68</h1><sub><b>AUTOMATIC TESTS</b><br/>all passing</sub></td>
  </tr>
</table>

<br/>

## 🚀 About the project

Online food delivery looks simple from the outside: a customer orders and a rider delivers. Behind it, the system must decide **which order goes first, which rider gets it, and how to find any order again in a moment**. Those are exactly the problems that data structures solve.

This project is a complete, working delivery system. The core structures live in the [`dsa`](src/dsa) package and are **written from scratch**. We did not use `PriorityQueue`, `HashMap`, `Stack` or `Collections.sort` for the logic. Every structure answers a real question in the system, so every choice can be explained.

> 🎓 **Academic project.** Data Structures and Algorithms, Department of Computer Science, Sukkur IBA University.

<br/>

<a name="features"></a>
## ✨ Features

<table>
  <tr>
    <td width="33%" valign="top">
      <h3>🛒 Customer</h3>
      <ul>
        <li>Register or log in with a phone number</li>
        <li>Menu with food pictures</li>
        <li>Search by the first letters of a name</li>
        <li>Filter by category</li>
        <li>Cart with <b>Undo</b></li>
        <li>Normal, High or Express delivery</li>
        <li><b>Track</b> an order and see its history</li>
        <li>Cancel before dispatch</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>🧭 Admin</h3>
      <ul>
        <li>Live cards: express waiting, normal waiting, free riders, orders in progress</li>
        <li>See both waiting lines</li>
        <li><b>Dispatch</b> the next order or reject one</li>
        <li>Add and update food and categories</li>
        <li>Add riders, set them on or off duty</li>
        <li>4 sorted reports and total revenue</li>
        <li>Full status history of any order</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>🛵 Rider</h3>
      <ul>
        <li>Choose who you are</li>
        <li>See your assigned orders</li>
        <li>Mark <b>Picked up</b></li>
        <li>Mark <b>Delivered</b> or <b>Delivery failed</b></li>
        <li>Go back to the end of the rider ring for the next delivery</li>
      </ul>
    </td>
  </tr>
</table>

<p align="center"><sub>Also: 5 colour themes · striped tables with colour-coded status · a picture for every food (your own photo, or one the program draws)</sub></p>

<br/>

<a name="data-structures"></a>
## 🧠 Data structures

All of them are in [`src/dsa`](src/dsa), contain no domain code, and are tested on their own.

| | Structure | Class | What it does in the project | Time |
|:-:|---|---|---|---|
| 🚶 | **Linked queue** (FIFO) | `LinkedQueue` | Normal orders, served first come first served | enqueue / dequeue **O(1)** |
| ⚡ | **Max-heap** (priority queue) | `MaxHeap` | Express and aged orders. The order with the highest score always goes first | insert / extractMax **O(log n)**, peek **O(1)**, rebuild **O(n)** |
| ↩️ | **Stack** | `UndoStack` | Cart **Undo**: the last action is undone first | push / pop **O(1)** |
| 🔍 | **Hash table** (chaining) | `HashTable` | Find an order by ID for tracking. Doubles at load factor 0.75. Also counts items in reports | average **O(1)** |
| 🔄 | **Circular queue** | `CircularQueue` | Free riders in a ring. After a delivery the rider goes to the back, so work is shared fairly | **O(1)** |
| 🌳 | **Binary search tree** | `BinarySearchTree` | Menu sorted by name. Range search finds every name that starts with the typed letters | average **O(log n)** |
| 🔗 | **Linked list** | `SinglyLinkedList` | The lines of the cart | addLast **O(1)** |
| 📊 | **Merge sort / quick sort** | `Sorter` | Reports: sales, popular items, rider performance | **O(n log n)** |

<sub>Recursion is used in the tree operations, in merge sort and in quick sort.</sub>

### ⏱ Aging: nobody waits forever

If only the heap decided, a normal order could wait forever behind express orders. So every waiting order gets a score:

```
score = priority + minutes waited / 5
```

A normal order waits in the FIFO queue. When its score reaches **3**, it moves into the max-heap (a priority-1 order is promoted after 10 minutes). Scores change with time, so the heap is rebuilt (bottom-up heapify) before every dispatch.

### 🎯 What happens when the admin presses **Dispatch next order**

| Step | What happens |
|:-:|---|
| **1** | Aging is applied. The next order is chosen: the max-heap first, then the FIFO queue |
| **2** | The next free rider is taken from the front of the rider ring |
| **3** | The database is updated in one transaction: status `CONFIRMED`, then `ASSIGNED`, rider saved on the order, rider marked busy |
| **4** | Only after the database accepts it, the order and the rider leave the in-memory structures |

<br/>

<a name="architecture"></a>
## 🏗 Architecture

The code is split into layers and each layer has one job. **Screens never touch the database.**

```mermaid
flowchart LR
    UI["🖥 Screens<br/>admin · customer · rider · ui"] --> SV["⚙️ service<br/>rules and flow"]
    SV --> DS["🧠 dsa<br/>our own data structures"]
    SV --> DAO["🗃 dao<br/>JDBC and SQL"]
    DAO --> DB[("🐬 MySQL")]
    SV -.-> M["📦 model<br/>data classes"]
```

| Package | Job |
|---|---|
| `dsa` | Our own data structures and algorithms |
| `model` | Plain data classes: `Customer`, `Category`, `FoodItem`, `Order`, `OrderItem`, `OrderStatusHistory`, `Rider`. `Order` also holds the allowed status changes |
| `dao` | All the SQL, one class per table, with `PreparedStatement`. `OrderDAO` saves an order, its items, the stock and the history in **one transaction** |
| `database` | `DBConnection`. Reads the MySQL settings from `config.properties`, so no password is written in the code |
| `service` | The rules: `OrderDispatcher`, `DeliveryService`, `RiderService`, `MenuService`, `Cart`, `OrderService`, `CustomerService`, `ReportService`, `AppContext` |
| `customer` · `admin` · `rider` | The three Swing windows |
| `ui` | Shared screen helpers (`UI`) and the food pictures (`FoodImages`) |

### 🔁 Order life cycle

```mermaid
flowchart LR
    A[PENDING] --> B[CONFIRMED] --> C[ASSIGNED] --> D[OUT_FOR_DELIVERY] --> E[DELIVERED]
    A -.-> X[CANCELLED / REJECTED]
    B -.-> X
    C -.-> F[DELIVERY_FAILED]
    D -.-> F
```

The allowed changes are checked in one place (`Order.isValidTransition`), so an order can never jump from `PENDING` straight to `DELIVERED`. Cancelling or rejecting an order gives its stock back. The schema also allows `PREPARING` and `READY`, but the screens do not use them.

<br/>

<a name="database"></a>
## 🗄 Database

Database name: **`home_delivery_db`**, seven tables.

```mermaid
erDiagram
    CUSTOMERS ||--o{ ORDERS : places
    RIDERS |o--o{ ORDERS : delivers
    ORDERS ||--|{ ORDER_ITEMS : contains
    FOOD_ITEMS ||--o{ ORDER_ITEMS : "ordered as"
    CATEGORIES ||--o{ FOOD_ITEMS : groups
    ORDERS ||--o{ ORDER_STATUS_HISTORY : logs
```

<details>
<summary><b>📋 What each table stores</b></summary>
<br/>

| Table | Purpose |
|---|---|
| `customers` | Name, phone (unique), email (unique, optional), address |
| `categories` | Food categories |
| `food_items` | Menu items with price, stock and availability |
| `riders` | Rider data, availability and number of active deliveries |
| `orders` | One row per order: customer, rider (empty until dispatch), address, subtotal, delivery fee, total, priority 1 to 5, status |
| `order_items` | The lines of an order. Food name and price are saved at order time, so an old order never changes when the menu price changes |
| `order_status_history` | Every status change with time and who made it (customer, admin, rider) |

`CHECK` constraints reject wrong data, for example a negative price, a total that does not equal subtotal plus delivery fee, or an unknown status.

</details>

<details>
<summary><b>📁 Project structure</b></summary>
<br/>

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

</details>

<br/>

<a name="getting-started"></a>
## ⚙️ Getting started

**You need:** Java JDK **17+** (check with `javac -version`) · MySQL **8.0.16+** (older versions ignore `CHECK` constraints) · MySQL Workbench or the `mysql` command line.

### 1️⃣ Create the database

Start MySQL, then run the SQL files in this order. Run each one **once**.

| Order | File | What it does |
|:-:|---|---|
| 1 | `database/schema.sql` | Creates the database and the 7 tables |
| 2 | `database/sample_data.sql` | *(optional)* 5 categories, 14 foods, 4 riders, 1 demo customer |

```
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

To start again from zero, run `DROP DATABASE home_delivery_db;` first and repeat.

### 2️⃣ Add your MySQL settings

Create a file named **`config.properties`** inside the **`src`** folder:

```properties
db.url=jdbc:mysql://localhost:3306/home_delivery_db?useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
admin.password=admin123
```

> 🔒 This file is in `.gitignore`, so your password is never uploaded. Never commit it.

### 3️⃣ Compile and run

Open a terminal **inside the `src` folder**. On Windows: open `src` in File Explorer, click the address bar, type `cmd` and press <kbd>Enter</kbd>.

<details open>
<summary><b>🪟 Windows (CMD)</b></summary>

```
del /s /q *.class
javac Main.java
java -cp ".;mysql-connector-j-9.6.0.jar" Main
```

</details>

<details>
<summary><b>🪟 Windows (PowerShell)</b></summary>

```
Get-ChildItem -Recurse -Filter *.class | Remove-Item
javac Main.java
java -cp ".;mysql-connector-j-9.6.0.jar" Main
```

</details>

<details>
<summary><b>🐧 Linux / 🍎 macOS</b></summary>

```
find . -name "*.class" -delete
javac Main.java
java -cp ".:mysql-connector-j-9.6.0.jar" Main
```

</details>

<details>
<summary><b>💻 VS Code</b></summary>
<br/>

Open the project folder → in *Java Projects → Referenced Libraries* click **+** and add `src/mysql-connector-j-9.6.0.jar` → open `src/Main.java` → click **Run**.

</details>

The first line deletes old compiled files, the second compiles the project (no output means success), and the third starts it.

> ⚠️ Open the Customer, Admin and Rider windows **from the same launcher**. The waiting lines live in memory and are shared by the three windows, so three separate runs would not see each other.

<br/>

<a name="demo"></a>
## 🎬 Demo

A launcher opens with three cards and a **colour theme** setting.

| Window | Login |
|---|---|
| 🛒 **Customer** | Phone `03001234567` (demo customer from the sample data), or create a new account |
| 🧭 **Admin** | Password `admin123` (the value of `admin.password` in `config.properties`) |
| 🛵 **Rider** | No password. Choose a rider from the list |

### Try it in 2 minutes

| | Where | What to do | What you see |
|:-:|---|---|---|
| **1** | Customer | Search `ch`, add *Chicken Biryani* and a drink, press **Undo**, place a **Normal** order, then an **Express** order | Menu sorted by name; undo removes the last action (stack) |
| **2** | Admin → Orders and Dispatch | Look at the two tables, then press **Dispatch next order** | Express order is in the max-heap and goes first, even though it came last |
| **3** | Admin → Riders | Look at the ring | The assigned rider has left the ring; the others wait their turn |
| **4** | Rider | Choose the rider, **Picked up**, then **Delivered** | Rider returns to the back of the ring |
| **5** | Customer → My Orders | Enter the order number, **Track** | Order found instantly (hash table) with its full history |
| **6** | Admin → Reports | Open each report | Sorted sales, popular items, rider performance |

### 💸 Delivery speeds

| Speed | Priority | Delivery fee |
|---|:-:|---:|
| Normal | 1 | Rs. 50 |
| High | 3 | Rs. 75 |
| Express | 5 | Rs. 100 |

Priority 3 or more counts as express and goes straight into the max-heap.

<details>
<summary><b>🖼 Food pictures: how to add your own photos</b></summary>
<br/>

- Put a photo in `src/images/` named like the food: `zinger-burger.jpg`, `chicken-biryani.png`, `kheer.jpg`.
- Capital letters, spaces, `-` and `_` do not matter. `.png`, `.jpg`, `.jpeg`, `.gif` and `.bmp` work. One or two wrong letters in the name are accepted.
- The photo is cropped to a square from the middle. Any size is fine.
- If there is no photo, the program draws a picture (burger, pizza, plate, drink or dessert).
- `.webp` is not supported. Convert it to JPG or PNG first. Restart the program after adding photos.

</details>

<br/>

<a name="tests"></a>
## 🧪 Tests

[`src/dsa/DsaTests.java`](src/dsa/DsaTests.java) runs **68 automatic checks** and needs no database. It covers:

- the max-heap on 500 random numbers, and rebuild after scores change
- the hash table with forced collisions and resizing
- the circular queue when it wraps around the array
- the binary search tree, including removing nodes
- merge sort and quick sort against `Arrays.sort`
- the dispatcher with aging, and the cart with undo

From the project folder:

```
javac -sourcepath src -d out src\dsa\DsaTests.java
java -cp out dsa.DsaTests
```

On Linux or macOS use `/` instead of `\`. The last line printed is `Passed: 68   Failed: 0`. The database part and the screens were tested by running the program by hand.

<br/>

<a name="troubleshooting"></a>
## 🛠 Troubleshooting

<details>
<summary><b>“Could not start the system”</b></summary>
<br/>

MySQL is not running, `schema.sql` was not run, or the password in `src/config.properties` is wrong. The message on the screen shows the exact reason.

</details>

<details>
<summary><b><code>javac</code> is not recognized</b></summary>
<br/>

The JDK is not installed, or it is not in PATH. Check with `javac -version`.

</details>

<details>
<summary><b>“No suitable driver”</b></summary>
<br/>

The MySQL jar is not on the classpath. Use the full `java -cp ...` command above and keep `mysql-connector-j-9.6.0.jar` inside `src`.

</details>

<details>
<summary><b><code>NoClassDefFoundError</code> (for example <code>Cart$Line</code>)</b></summary>
<br/>

Old compiled files are mixed with new ones. Delete all `.class` files and compile again (the first command in the run steps does this).

</details>

<details>
<summary><b>Config file not found</b></summary>
<br/>

Start the program from the `src` folder (or the project folder). The file must be named `src/config.properties`.

</details>

<details>
<summary><b>A food shows no photo / Run button missing in VS Code</b></summary>
<br/>

Check the photo name and that it is inside `src/images/`, then restart. For the missing Run button, install the *Extension Pack for Java*.

</details>

<br/>

## ⚠️ Limitations and next steps

- The waiting lines are kept in memory and are rebuilt from the database every time the program starts.
- There are no payments, no map and no live tracking of riders. The next free rider in the ring gets the next order.
- Database calls run on the Swing thread, which is fine for a small demo.

**Ideas for later:** a map with shortest routes · several restaurants · one rider carrying more than one order · customer passwords.

<br/>

## 🧰 Built with

<p align="center">
  <img src="https://skillicons.dev/icons?i=java,mysql,git,github,vscode&theme=dark" alt="Java, MySQL, Git, GitHub, VS Code" />
</p>
<p align="center"><sub>Java 17 · Swing · JDBC · MySQL · Java2D (food pictures)</sub></p>

<br/>

## 👥 Team

| | Name | GitHub |
|:-:|---|---|
| 👤 | **Bharat Kumar** | [@BharatKumar292](https://github.com/BharatKumar292) |
| 👤 | **Wadhoo Mal** | [Wadhoo-Mal](https://github.com/) |

**Course:** Data Structure and Algorithms  ·  **Instructor:** Dr. Faheem Akhtar Rajputt
**Department of Computer Science, Sukkur IBA University**

<!--
To add screenshots: save them in docs/screenshots/ and paste this where you want them.

<p align="center">
  <img src="docs/screenshots/launcher.png" width="46%" alt="Launcher"/>
  <img src="docs/screenshots/admin.png" width="46%" alt="Admin dashboard"/>
</p>
-->

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:F5B700,100:0B132B&height=130&section=footer" alt="footer" width="100%"/>

</div>