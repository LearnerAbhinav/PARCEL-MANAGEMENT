USE auth_db;
INSERT INTO users (user_id, password_hash, role, active) VALUES ('customer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'CUSTOMER', 1);
INSERT INTO users (user_id, password_hash, role, active) VALUES ('officer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'OFFICER', 1);
INSERT INTO users (user_id, password_hash, role, active) VALUES ('admin1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'ADMIN', 1);
