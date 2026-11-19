CREATE DATABASE IF NOT EXISTS home_delivery_db;

USE home_delivery_db;


-- 1. CUSTOMERS TABLE

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    address VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- 2. CATEGORIES TABLE

CREATE TABLE categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL UNIQUE
);


-- 3. FOOD ITEMS TABLE

CREATE TABLE food_items (
    food_id INT PRIMARY KEY AUTO_INCREMENT,
    food_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    description VARCHAR(255),
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    availability BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_food_category
    FOREIGN KEY (category_id)
    REFERENCES categories(category_id),

    CONSTRAINT chk_food_price
    CHECK (price > 0),

    CONSTRAINT chk_food_stock
    CHECK (stock_quantity >= 0),

    UNIQUE (food_name, category_id)
);


-- 4. RIDERS TABLE

CREATE TABLE riders (
    rider_id INT PRIMARY KEY AUTO_INCREMENT,
    rider_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(50) NOT NULL,
    availability BOOLEAN NOT NULL DEFAULT TRUE,
    active_deliveries INT NOT NULL DEFAULT 0,

    CONSTRAINT chk_active_deliveries
    CHECK (active_deliveries >= 0)
);


-- 5. ORDERS TABLE

CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    rider_id INT DEFAULT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    delivery_address VARCHAR(255) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 50.00,
    total_amount DECIMAL(10,2) NOT NULL,
    priority TINYINT NOT NULL DEFAULT 1,
    order_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    CONSTRAINT fk_order_customer
    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id),

    CONSTRAINT fk_order_rider
    FOREIGN KEY (rider_id)
    REFERENCES riders(rider_id)
    ON DELETE SET NULL,

    CONSTRAINT chk_order_subtotal
    CHECK (subtotal >= 0),

    CONSTRAINT chk_delivery_fee
    CHECK (delivery_fee >= 0),

    CONSTRAINT chk_total_amount
    CHECK (total_amount = subtotal + delivery_fee),

    CONSTRAINT chk_order_priority
    CHECK (priority BETWEEN 1 AND 5),

    CONSTRAINT chk_order_status
    CHECK (order_status IN (
        'PENDING',
        'CONFIRMED',
        'PREPARING',
        'READY',
        'ASSIGNED',
        'OUT_FOR_DELIVERY',
        'DELIVERED',
        'REJECTED',
        'CANCELLED',
        'DELIVERY_FAILED'
    ))
);


-- 6. ORDER ITEMS TABLE

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    food_id INT NOT NULL,
    food_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_item_order
    FOREIGN KEY (order_id)
    REFERENCES orders(order_id)
    ON DELETE CASCADE,

    CONSTRAINT fk_item_food
    FOREIGN KEY (food_id)
    REFERENCES food_items(food_id),

    CONSTRAINT chk_item_quantity
    CHECK (quantity > 0),

    CONSTRAINT chk_item_price
    CHECK (unit_price > 0)
);


-- 7. ORDER STATUS HISTORY TABLE

CREATE TABLE order_status_history (
    history_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    changed_by_role VARCHAR(20) NOT NULL,

    CONSTRAINT fk_history_order
    FOREIGN KEY (order_id)
    REFERENCES orders(order_id)
    ON DELETE CASCADE,

    CONSTRAINT chk_changed_by
    CHECK (changed_by_role IN ('CUSTOMER', 'ADMIN', 'RIDER', 'SYSTEM'))
);


-- INDEXES FOR FASTER SEARCHING

CREATE INDEX idx_food_name
ON food_items(food_name);

CREATE INDEX idx_order_customer
ON orders(customer_id);

CREATE INDEX idx_order_status
ON orders(order_status);

CREATE INDEX idx_order_date
ON orders(order_date);

CREATE INDEX idx_order_rider
ON orders(rider_id);

CREATE INDEX idx_history_order
ON order_status_history(order_id);