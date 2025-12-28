MERGE INTO users (id, email, password, full_name, role) 
KEY (id)
VALUES (1, 'admin@example.com', 'encoded', 'Admin User', 'ADMIN');