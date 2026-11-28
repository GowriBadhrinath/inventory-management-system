CREATE DATABASE inventory_management;

USE inventory_management;

CREATE TABLE categories (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);



CREATE TABLE suppliers (
    supplier_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    supplier_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(20),
    address VARCHAR(255)
);

CREATE TABLE products (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku VARCHAR(50) NOT NULL UNIQUE,
    product_name VARCHAR(150) NOT NULL,
    description VARCHAR(255),
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 5,
    category_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_product_price
        CHECK (price >= 0),

    CONSTRAINT chk_stock_quantity
        CHECK (stock_quantity >= 0),

    CONSTRAINT chk_reorder_level
        CHECK (reorder_level >= 0),

    CONSTRAINT fk_product_category
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id),

    CONSTRAINT fk_product_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES suppliers(supplier_id)
);

CREATE TABLE stock_transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    transaction_type ENUM('IN', 'OUT') NOT NULL,
    quantity INT NOT NULL,
    remarks VARCHAR(255),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_transaction_quantity
        CHECK (quantity > 0),

    CONSTRAINT fk_transaction_product
        FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

Purpose: Keeps a record of stock movements.
- IN → stock received from supplier.
- OUT → stock issued, sold, or removed.


INSERT INTO categories (category_name, description) VALUES
('Electronics', 'Electronic devices and accessories'),
('Office Supplies', 'Office stationery and supplies'),
('Furniture', 'Office and home furniture'),
('Networking', 'Networking devices and accessories'),
('Accessories', 'Computer and electronic accessories');

INSERT INTO suppliers (supplier_name, email, phone, address) VALUES
('TechSource LLC', 'sales@techsource.com', '2145551001', 'Dallas, TX'),
('Office World', 'sales@officeworld.com', '2145551002', 'Plano, TX'),
('Furniture Hub', 'contact@furniturehub.com', '2145551003', 'Frisco, TX'),
('Network Solutions', 'sales@networksolutions.com', '2145551004', 'Irving, TX'),
('Gadget Supply Co', 'info@gadgetsupply.com', '2145551005', 'Richardson, TX');


INSERT INTO products
(sku, product_name, description, price, stock_quantity, reorder_level, category_id, supplier_id)
VALUES
('ELEC-001', 'Laptop', 'Business laptop 16GB RAM', 850.00, 20, 5, 1, 1),
('ELEC-002', 'Monitor', '24 inch LED monitor', 180.00, 15, 5, 1, 1),
('ELEC-003', 'Keyboard', 'Wireless keyboard', 35.00, 30, 10, 1, 5),
('ELEC-004', 'Mouse', 'Wireless mouse', 20.00, 40, 10, 1, 5),

('OFF-001', 'Notebook', 'A5 ruled notebook', 5.00, 100, 20, 2, 2),
('OFF-002', 'Pen Pack', 'Pack of 10 blue pens', 8.00, 75, 15, 2, 2),
('OFF-003', 'Printer Paper', 'A4 paper 500 sheets', 7.50, 50, 10, 2, 2),

('FUR-001', 'Office Chair', 'Ergonomic office chair', 150.00, 8, 3, 3, 3),
('FUR-002', 'Office Desk', 'Standard office desk', 250.00, 6, 2, 3, 3),

('NET-001', 'WiFi Router', 'Dual band WiFi router', 90.00, 12, 4, 4, 4),
('NET-002', 'Network Switch', '8 port Gigabit switch', 65.00, 10, 3, 4, 4),

('ACC-001', 'USB-C Cable', '1 meter USB-C cable', 12.00, 60, 15, 5, 5);

INSERT INTO stock_transactions
(product_id, transaction_type, quantity, remarks)
VALUES
(1, 'IN', 20, 'Opening stock'),
(2, 'IN', 15, 'Opening stock'),
(3, 'IN', 30, 'Opening stock'),
(4, 'IN', 40, 'Opening stock'),
(5, 'IN', 100, 'Opening stock'),
(6, 'IN', 75, 'Opening stock'),
(7, 'IN', 50, 'Opening stock'),
(8, 'IN', 8, 'Opening stock'),
(9, 'IN', 6, 'Opening stock'),
(10, 'IN', 12, 'Opening stock'),
(11, 'IN', 10, 'Opening stock'),
(12, 'IN', 60, 'Opening stock');

SHOW TABLES;

SELECT * FROM categories;

SELECT * FROM suppliers;

SELECT * FROM products;

SELECT * FROM stock_transactions;

-- View products along with category and supplier: 
SELECT
    p.product_id,
    p.sku,
    p.product_name,
    p.price,
    p.stock_quantity,
    c.category_name,
    s.supplier_name
FROM products p
JOIN categories c
    ON p.category_id = c.category_id
JOIN suppliers s
    ON p.supplier_id = s.supplier_id;


--Find low-stock products:
SELECT
    product_name,
    stock_quantity,
    reorder_level
FROM products
WHERE stock_quantity <= reorder_level;

