-- V4 migration copied into backend resources
CREATE TABLE IF NOT EXISTS review_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resource_type VARCHAR(64),
  resource_id BIGINT,
  reviewer_id BIGINT,
  result VARCHAR(32),
  comment TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_review_resource (resource_type, resource_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS invitations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  inviter_id BIGINT,
  invitee_id BIGINT,
  project_id BIGINT,
  status VARCHAR(32) DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY ux_invite_unique (inviter_id, invitee_id, project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
