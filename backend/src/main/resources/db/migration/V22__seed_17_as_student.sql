-- Ensure '17' exists and is a STUDENT

-- 1. Create user '17' if missing
INSERT INTO users (username, email, password_hash, status)
SELECT '17', '17@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = '17');

-- 2. Create profile for '17'
INSERT INTO user_profile (user_id, display_name, major, year)
SELECT id, 'User 17', '计算机科学', 2024
FROM users WHERE username = '17'
AND NOT EXISTS (SELECT 1 FROM user_profile WHERE user_id = users.id);

-- 3. Ensure role is STUDENT
DELETE FROM user_roles WHERE user_id = (SELECT id FROM users WHERE username = '17');

INSERT INTO user_roles (user_id, role_id, scope_type, scope_id)
SELECT u.id, r.id, 'GLOBAL', 0
FROM users u
JOIN roles r ON r.code = 'ROLE_STUDENT'
WHERE u.username = '17';
