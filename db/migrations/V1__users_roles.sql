-- V1: users, user_profile, roles, permissions, role_permissions, user_roles
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  external_id VARCHAR(128) NULL,
  username VARCHAR(64) NOT NULL,
  email VARCHAR(128),
  phone_encrypted VARBINARY(512),
  password_hash VARCHAR(255),
  status TINYINT DEFAULT 1,
  academy_id BIGINT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY ux_users_username (username),
  INDEX idx_users_academy (academy_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_profile (
  user_id BIGINT PRIMARY KEY,
  display_name VARCHAR(128),
  major VARCHAR(128),
  year SMALLINT,
  skills JSON,
  projects_count INT DEFAULT 0,
  peer_score DECIMAL(3,2) DEFAULT 0.00,
  profile_vector BLOB,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(64),
  code VARCHAR(64) UNIQUE,
  description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS permissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(128),
  code VARCHAR(128) UNIQUE,
  resource VARCHAR(128),
  action VARCHAR(64),
  description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS role_permissions (
  role_id BIGINT,
  permission_id BIGINT,
  PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_roles (
  user_id BIGINT,
  role_id BIGINT,
  scope_type VARCHAR(32) DEFAULT 'GLOBAL',
  scope_id BIGINT NULL,
  PRIMARY KEY (user_id, role_id, scope_type, scope_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
