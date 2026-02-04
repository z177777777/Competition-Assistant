-- Add real mentor data for testing

-- Ensure role exists (id 2 is ROLE_TUTOR from seed_data, but let's be safe)
-- Insert sample tutors if not exist
INSERT INTO users (username, email, password_hash, status, created_at)
SELECT 'tutor_zhang', 'zhang@edu.cn', '$2a$10$placeholder', 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'tutor_zhang');

INSERT INTO users (username, email, password_hash, status, created_at)
SELECT 'tutor_li', 'li@edu.cn', '$2a$10$placeholder', 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'tutor_li');

-- Assign ROLE_TUTOR (assuming id 2 is tutor from seed_data.sql: 1=Student, 2=Tutor, 3=Org, 4=Admin)
-- We need to find the user ids we just inserted or that exist
INSERT INTO user_roles (user_id, role_id)
SELECT id, 2 FROM users WHERE username IN ('tutor_zhang', 'tutor_li')
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = users.id AND role_id = 2);

-- Add Profile data
INSERT INTO user_profile (user_id, display_name, major, skills)
SELECT id, '张教授', '计算机科学与技术', '["机器学习", "算法"]'
FROM users WHERE username = 'tutor_zhang'
ON DUPLICATE KEY UPDATE display_name = VALUES(display_name);

INSERT INTO user_profile (user_id, display_name, major, skills)
SELECT id, '李老师', '软件工程', '["Java", "微服务", "架构设计"]'
FROM users WHERE username = 'tutor_li'
ON DUPLICATE KEY UPDATE display_name = VALUES(display_name);
