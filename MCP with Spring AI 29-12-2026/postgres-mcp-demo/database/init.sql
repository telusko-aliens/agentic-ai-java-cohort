-- Fictional sample data for Telusko's classroom demonstration.
-- Executed only when PostgreSQL initializes a new data volume.
BEGIN;

-- Customers
CREATE TABLE customers (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL
);

-- Products
CREATE TABLE products (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price NUMERIC(12,2) NOT NULL CHECK (price >= 0)
);

-- Orders (price at the time of purchase)
CREATE TABLE orders (
    id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(id),
    product_id INTEGER NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED', 'CANCELLED'))
);

INSERT INTO customers VALUES
    (1, 'Asha', 'Bengaluru'),
    (2, 'Ravi', 'Hyderabad'),
    (3, 'Neha', 'Pune'),
    (4, 'Imran', 'Chennai');

INSERT INTO products VALUES
    (1, 'Laptop', 60000),
    (2, 'Keyboard', 1500),
    (3, 'Monitor', 12000),
    (4, 'Mouse', 800);

INSERT INTO orders VALUES
    (101, 1, 1, 1, 60000, '2026-12-01', 'COMPLETED'),
    (102, 1, 2, 2, 1500,  '2026-12-02', 'COMPLETED'),
    (103, 2, 3, 2, 12000, '2026-12-03', 'COMPLETED'),
    (104, 2, 4, 3, 800,   '2026-12-04', 'COMPLETED'),
    (105, 3, 2, 4, 1500,  '2026-12-05', 'COMPLETED'),
    (106, 4, 4, 5, 800,   '2026-12-06', 'COMPLETED'),
    (107, 3, 1, 1, 60000, '2026-12-07', 'CANCELLED');

-- Use a separate non-admin role for the MCP server.
CREATE ROLE mcp_reader LOGIN PASSWORD 'demo_reader_pw'
    NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION;

-- Only allow the required database permissions.
REVOKE CONNECT, TEMPORARY ON DATABASE salesdb FROM PUBLIC;
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT CONNECT ON DATABASE salesdb TO mcp_reader;
GRANT USAGE ON SCHEMA public TO mcp_reader;
GRANT SELECT ON customers, products, orders TO mcp_reader;

-- Additional protection for the classroom read-only connection.
ALTER ROLE mcp_reader IN DATABASE salesdb SET default_transaction_read_only = on;
ALTER ROLE mcp_reader IN DATABASE salesdb SET statement_timeout = '10s';

COMMIT;
