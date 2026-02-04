-- Ensure admin user exists
INSERT INTO users (username, email, password_hash, status)
SELECT 'admin', 'admin@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Assign ROLE_ADMIN (Assuming ID 4 based on seed_data convention, or we look it up if we had roles table populated consistently)
-- The current system seems to use specific role names/inference more than strict RBAC for AuthController login details,
-- but having the user in DB is the critical part for AuthController.login() to find it.
