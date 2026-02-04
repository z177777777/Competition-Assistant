INSERT INTO roles (name, code, description) 
SELECT '学生', 'ROLE_STUDENT', '普通学生角色' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_STUDENT');

INSERT INTO roles (name, code, description) 
SELECT '导师', 'ROLE_TUTOR', '导师角色' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_TUTOR');

INSERT INTO roles (name, code, description) 
SELECT '管理员', 'ROLE_ADMIN', '系统管理员' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_ADMIN');

INSERT INTO roles (name, code, description) 
SELECT '组织者', 'ROLE_ORG', '赛事组织者' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_ORG');
