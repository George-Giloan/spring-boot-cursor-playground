-- Sample data for Users table
INSERT INTO users (username, email, first_name, last_name, created_at, updated_at) VALUES
('john_doe', 'john.doe@email.com', 'John', 'Doe', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('jane_smith', 'jane.smith@email.com', 'Jane', 'Smith', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('bob_wilson', 'bob.wilson@email.com', 'Bob', 'Wilson', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('alice_brown', 'alice.brown@email.com', 'Alice', 'Brown', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Sample data for Products table
INSERT INTO products (name, description, price, stock_quantity, category, user_id, created_at, updated_at) VALUES
('Laptop', 'High-performance laptop for work and gaming', 1299.99, 50, 'Electronics', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Smartphone', 'Latest model smartphone with advanced features', 899.99, 100, 'Electronics', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Coffee Maker', 'Automatic coffee maker for daily use', 149.99, 25, 'Appliances', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Running Shoes', 'Comfortable running shoes for sports', 89.99, 75, 'Sports', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Book: Java Programming', 'Comprehensive guide to Java programming', 49.99, 200, 'Books', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Headphones', 'Wireless noise-canceling headphones', 199.99, 30, 'Electronics', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Yoga Mat', 'Premium yoga mat for exercise', 39.99, 60, 'Sports', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Desk Lamp', 'LED desk lamp with adjustable brightness', 79.99, 40, 'Furniture', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
