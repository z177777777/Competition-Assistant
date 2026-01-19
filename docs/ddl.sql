-- 智赛通核心数据库 DDL
-- users
CREATE TABLE users (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- user_profile
CREATE TABLE user_profile (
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

-- roles, permissions
CREATE TABLE roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(64),
  code VARCHAR(64) UNIQUE,
  description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE permissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(128),
  code VARCHAR(128) UNIQUE,
  resource VARCHAR(128),
  action VARCHAR(64),
  description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE role_permissions (
  role_id BIGINT,
  permission_id BIGINT,
  PRIMARY KEY (role_id, permission_id),
  FOREIGN KEY (role_id) REFERENCES roles(id),
  FOREIGN KEY (permission_id) REFERENCES permissions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_roles (
  user_id BIGINT,
  role_id BIGINT,
  scope_type VARCHAR(32) DEFAULT 'GLOBAL',
  scope_id BIGINT NULL,
  PRIMARY KEY (user_id, role_id, scope_type, scope_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- competitions
CREATE TABLE competitions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  summary TEXT,
  organizer_id BIGINT NOT NULL,
  status VARCHAR(32) DEFAULT 'DRAFT',
  tags JSON,
  registration_start DATETIME,
  registration_end DATETIME,
  event_start DATETIME,
  event_end DATETIME,
  rules JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_competition_status (status),
  INDEX idx_competition_org (organizer_id),
  INDEX idx_competition_event_start (event_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- teams
CREATE TABLE teams (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  competition_id BIGINT,
  name VARCHAR(255),
  leader_id BIGINT,
  status VARCHAR(32) DEFAULT 'OPEN',
  metadata JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_team_comp (competition_id),
  FOREIGN KEY (competition_id) REFERENCES competitions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE team_members (
  team_id BIGINT,
  user_id BIGINT,
  role_in_team VARCHAR(64),
  joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (team_id, user_id),
  FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- projects / assets / versions
CREATE TABLE projects (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id BIGINT,
  title VARCHAR(255),
  description TEXT,
  progress JSON,
  current_version_id BIGINT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_project_team (team_id),
  FOREIGN KEY (team_id) REFERENCES teams(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE assets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT,
  filename VARCHAR(512),
  storage_path VARCHAR(1024),
  size BIGINT,
  checksum VARCHAR(128),
  uploader_id BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_assets_project (project_id),
  FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE material_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  asset_id BIGINT,
  version_no INT,
  storage_path VARCHAR(1024),
  uploader_id BIGINT,
  change_log VARCHAR(512),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_material_asset (asset_id, version_no),
  FOREIGN KEY (asset_id) REFERENCES assets(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE review_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resource_type VARCHAR(64),
  resource_id BIGINT,
  reviewer_id BIGINT,
  result VARCHAR(32),
  comment TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_review_resource (resource_type, resource_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE invitations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  inviter_id BIGINT,
  invitee_id BIGINT,
  project_id BIGINT,
  status VARCHAR(32) DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY ux_invite_unique (inviter_id, invitee_id, project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE match_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  project_id BIGINT,
  match_result JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_match_user (user_id),
  INDEX idx_match_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE audit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  action VARCHAR(128),
  resource_type VARCHAR(64),
  resource_id BIGINT,
  payload_before JSON,
  payload_after JSON,
  ip VARCHAR(64),
  user_agent VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_audit_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
