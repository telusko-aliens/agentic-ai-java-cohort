-- Expected: 4 customers and 4 products.
SELECT COUNT(*) FROM customers;
SELECT COUNT(*) FROM products;

-- Expected: 6 completed and 1 cancelled order.
SELECT status, COUNT(*) FROM orders GROUP BY status;

-- Expected: 99400.00 INR.
SELECT SUM(quantity * unit_price) AS revenue
FROM orders WHERE status = 'COMPLETED';

-- Expected: Laptop 60000, Monitor 24000, Keyboard 9000, Mouse 6400.
SELECT p.name, SUM(o.quantity * o.unit_price) AS revenue
FROM orders o JOIN products p ON p.id = o.product_id
WHERE o.status = 'COMPLETED'
GROUP BY p.name ORDER BY revenue DESC;
