-- Ensure 't17' exists and is a TUTOR

-- 1. Create user 't17' if missing
INSERT INTO users (username, email, password_hash, status)
SELECT 't17', 't17@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 't17');

-- 2. Create profile for 't17'
INSERT INTO user_profile (user_id, display_name, major, year)
SELECT id, 'Teacher 17', '计算机科学', 2020
FROM users WHERE username = 't17'
AND NOT EXISTS (SELECT 1 FROM user_profile WHERE user_id = users.id);

-- 3. Ensure role is TUTOR (Remove other roles first to be clean)
DELETE FROM user_roles WHERE user_id = (SELECT id FROM users WHERE username = 't17');

INSERT INTO user_roles (user_id, role_id, scope_type, scope_id)
SELECT u.id, r.id, 'GLOBAL', 0
FROM users u
JOIN roles r ON r.code = 'ROLE_TUTOR'
WHERE u.username = 't17';
