-- OPTIONAL sample data so you can try the program immediately.
-- Run this AFTER schema.sql. It does not change the schema.
-- (You can also add categories, food and riders from the Admin window instead.)

USE home_delivery_db;

INSERT INTO categories (category_name) VALUES
    ('Fast Food'), ('Desi'), ('Pizza'), ('Drinks'), ('Desserts');

INSERT INTO food_items (food_name, category_id, description, price, stock_quantity, availability) VALUES
    ('Zinger Burger',   (SELECT category_id FROM categories WHERE category_name='Fast Food'), 'Crispy chicken burger', 450.00, 40, TRUE),
    ('Club Sandwich',   (SELECT category_id FROM categories WHERE category_name='Fast Food'), 'Chicken club sandwich with fries', 400.00, 30, TRUE),
    ('French Fries',    (SELECT category_id FROM categories WHERE category_name='Fast Food'), 'Large salted fries', 200.00, 60, TRUE),
    ('Chicken Biryani', (SELECT category_id FROM categories WHERE category_name='Desi'), 'Sindhi style biryani with raita', 350.00, 50, TRUE),
    ('Chicken Karahi',  (SELECT category_id FROM categories WHERE category_name='Desi'), 'Half karahi with naan', 1200.00, 20, TRUE),
    ('Daal Chawal',     (SELECT category_id FROM categories WHERE category_name='Desi'), 'Yellow daal with rice', 250.00, 35, TRUE),
    ('Seekh Kabab',     (SELECT category_id FROM categories WHERE category_name='Desi'), '4 pieces with chutney', 500.00, 25, TRUE),
    ('Fajita Pizza',    (SELECT category_id FROM categories WHERE category_name='Pizza'), 'Medium fajita pizza', 1100.00, 20, TRUE),
    ('Pepperoni Pizza', (SELECT category_id FROM categories WHERE category_name='Pizza'), 'Medium pepperoni pizza', 1200.00, 15, TRUE),
    ('Cold Drink',      (SELECT category_id FROM categories WHERE category_name='Drinks'), '500 ml bottle', 100.00, 100, TRUE),
    ('Mint Margarita',  (SELECT category_id FROM categories WHERE category_name='Drinks'), 'Fresh mint lemonade', 220.00, 40, TRUE),
    ('Mango Shake',     (SELECT category_id FROM categories WHERE category_name='Drinks'), 'Fresh mango milkshake', 300.00, 30, TRUE),
    ('Gulab Jamun',     (SELECT category_id FROM categories WHERE category_name='Desserts'), '2 pieces', 150.00, 45, TRUE),
    ('Kheer',           (SELECT category_id FROM categories WHERE category_name='Desserts'), 'Traditional rice pudding', 180.00, 30, TRUE);

INSERT INTO riders (rider_name, phone, vehicle_type, availability, active_deliveries) VALUES
    ('Ali Raza',    '03111111111', 'Motorbike', TRUE, 0),
    ('Ahmed Khan',  '03122222222', 'Motorbike', TRUE, 0),
    ('Bilal Memon', '03133333333', 'Bicycle',   TRUE, 0),
    ('Sajid Ali',   '03144444444', 'Motorbike', TRUE, 0);

INSERT INTO customers (name, phone, email, address) VALUES
    ('Demo Customer', '03001234567', NULL, 'House 12, Barrage Road, Sukkur');
