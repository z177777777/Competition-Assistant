
-- Add mentor columns to teams
ALTER TABLE teams ADD COLUMN mentor_id BIGINT;
ALTER TABLE teams ADD COLUMN mentor_status VARCHAR(32) DEFAULT 'NONE';

-- Ensure basic roles exist
INSERT IGNORE INTO roles (name, code, description) VALUES 
('学生', 'ROLE_STUDENT', '普通学生'),
('导师', 'ROLE_TEACHER', '指导教师'),
('管理员', 'ROLE_ADMIN', '系统管理员');

-- Seed User: teacher1 (张教授)
INSERT INTO users (username, password_hash, status) VALUES ('teacher1', '123456', 1);
SET @uid1 = LAST_INSERT_ID();
INSERT INTO user_profile (user_id, display_name, major) VALUES (@uid1, '张教授', '计算机科学');
INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) 
SELECT @uid1, id, 'GLOBAL', 0 FROM roles WHERE code = 'ROLE_TEACHER';

-- Seed User: teacher2 (李博士)
INSERT INTO users (username, password_hash, status) VALUES ('teacher2', '123456', 1);
SET @uid2 = LAST_INSERT_ID();
INSERT INTO user_profile (user_id, display_name, major) VALUES (@uid2, '李博士', '软件工程');
INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) 
SELECT @uid2, id, 'GLOBAL', 0 FROM roles WHERE code = 'ROLE_TEACHER';

-- Seed Student: student1 (Just in case needed for testing)
INSERT INTO users (username, password_hash, status) VALUES ('student1', '123456', 1);
SET @uid3 = LAST_INSERT_ID();
INSERT INTO user_profile (user_id, display_name) VALUES (@uid3, '王同学');
INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) 
SELECT @uid3, id, 'GLOBAL', 0 FROM roles WHERE code = 'ROLE_STUDENT';
