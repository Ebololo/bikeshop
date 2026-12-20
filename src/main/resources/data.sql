INSERT INTO bikes (brand, bike_type, price, gears, quantity, hourly_rate) VALUES ('Trek',       'MOUNTAIN', 850.00,  21, 4,  8.00);
INSERT INTO bikes (brand, bike_type, price, gears, quantity, hourly_rate) VALUES ('Giant',      'ROAD',     1200.00, 18, 3, 10.00);
INSERT INTO bikes (brand, bike_type, price, gears, quantity, hourly_rate) VALUES ('Strider',    'KIDS',     150.00,  1,  9,  3.00);
INSERT INTO bikes (brand, bike_type, price, gears, quantity, hourly_rate) VALUES ('Create',     'FIXED',    400.00,  1,  4,  0.00);
INSERT INTO bikes (brand, bike_type, price, gears, quantity, hourly_rate) VALUES ('Cannondale', 'MOUNTAIN', 990.00,  24, 2,  8.00);

INSERT INTO customers (name, email) VALUES ('Aigul Asanova', 'aigul@example.com');
INSERT INTO customers (name, email) VALUES ('Bakyt Toktogulov', 'bakyt@example.com');

INSERT INTO rentals (customer_id, hours, status, created_at)
VALUES ((SELECT id FROM customers WHERE email = 'aigul@example.com'), 3, 'PENDING', CURRENT_TIMESTAMP);

INSERT INTO rental_items (rental_id, bike_id)
VALUES ((SELECT MIN(id) FROM rentals), (SELECT id FROM bikes WHERE brand = 'Trek'));
INSERT INTO rental_items (rental_id, bike_id)
VALUES ((SELECT MIN(id) FROM rentals), (SELECT id FROM bikes WHERE brand = 'Strider'));
