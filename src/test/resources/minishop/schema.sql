-- MiniShop's database. MiniShop runs this file every time it starts, so each start begins empty.
DROP ALL OBJECTS;

CREATE TABLE products (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100)  NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL CHECK (price > 0),
    stock INT           NOT NULL CHECK (stock >= 0)
);

CREATE TABLE customers (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE orders (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT           NOT NULL REFERENCES customers (id),
    status      VARCHAR(20)   NOT NULL,
    coupon      VARCHAR(20),
    total       DECIMAL(10,2) NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE order_items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT           NOT NULL REFERENCES orders (id),
    product_id INT           NOT NULL REFERENCES products (id),
    quantity   INT           NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL
);

CREATE TABLE emails (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT          NOT NULL REFERENCES orders (id),
    to_address VARCHAR(200) NOT NULL,
    subject    VARCHAR(200) NOT NULL,
    sent_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

INSERT INTO products (name, price, stock) VALUES
    ('Claw Hammer', 12.50, 20),
    ('Tape Measure 5m', 7.25, 15),
    ('Wood Saw', 18.00, 8),
    ('Safety Gloves', 4.10, 50),
    ('Workbench', 149.99, 2);

-- A user that can read every table and change nothing: for checks.
CREATE USER checker PASSWORD '';
GRANT SELECT ON SCHEMA PUBLIC TO checker;
