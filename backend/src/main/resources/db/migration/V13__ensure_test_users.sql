-- Ensure we have test users in DB for the 'Real' AuthController to work

-- 1. Student1 (The default 'student')
INSERT INTO users (username, email, password_hash, status)
SELECT 'student', 'student@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'student');

-- 2. Student2 (for "Another student")
INSERT INTO users (username, email, password_hash, status)
SELECT 'student2', 'student2@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'student2');

-- 3. Teacher (The default 'teacher')
-- Note: V12 might have added 'teacher1'/'teacher2', but let's ensure 'teacher' exists too as per frontend mock
INSERT INTO users (username, email, password_hash, status)
SELECT 'teacher', 'teacher@zst.com', '123456', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'teacher');

-- Assign Roles (Assuming standard IDs from seed: 1=Student, 2=Tutor, 4=Admin)
-- We'll try to look up Role IDs to be safe
SET @role_student = (SELECT id FROM roles WHERE code = 'ROLE_STUDENT' LIMIT 1);
SET @role_tutor = (SELECT id FROM roles WHERE code IN ('ROLE_TUTOR', 'ROLE_TEACHER') LIMIT 1);

-- Assign student role to student, student2
INSERT INTO user_roles (user_id, role_id)
SELECT id, @role_student FROM users WHERE username IN ('student', 'student2')
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = users.id);

-- Assign tutor role to teacher
INSERT INTO user_roles (user_id, role_id)
SELECT id, @role_tutor FROM users WHERE username = 'teacher'
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = users.id);

-- Profile for student2
INSERT INTO user_profile (user_id, display_name, major)
SELECT id, '李四同学', '网络工程'
FROM users WHERE username = 'student2'
ON DUPLICATE KEY UPDATE display_name = VALUES(display_name);

