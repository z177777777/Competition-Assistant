-- 初始种子数据（roles, permissions, admin user）

INSERT INTO roles (name, code, description) VALUES
('学生','ROLE_STUDENT','普通学生角色'),
('导师','ROLE_TUTOR','导师角色'),
('组织者','ROLE_ORG','赛事组织者'),
('管理员','ROLE_ADMIN','系统管理员');

-- 示例权限（可扩展）
INSERT INTO permissions (name, code, resource, action, description) VALUES
('创建赛事','competition:create','competition','create','创建赛事'),
('编辑赛事','competition:edit','competition','edit','编辑赛事'),
('发布赛事','competition:publish','competition','publish','发布赛事');

-- 关联角色与权限（示例）
-- 请替换为实际 role_id / permission_id
-- INSERT INTO role_permissions (role_id, permission_id) VALUES (4,1),(4,2),(3,1);

-- 创建管理员用户（密码请在部署时修改）
INSERT INTO users (external_id, username, email, password_hash, status) VALUES
('system_admin','admin','admin@example.com','$2a$10$placeholderhash',1);

-- 将 admin 赋予管理员角色（请替换实际 user_id, role_id）
-- INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) VALUES (1,4,'GLOBAL',NULL);
