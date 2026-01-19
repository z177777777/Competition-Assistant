-- V5: match_logs, audit_logs
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
  INDEX idx_audit_user (user_id)
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  user_agent VARCHAR(255),
  ip VARCHAR(64),
  payload_after JSON,
  payload_before JSON,
  resource_id BIGINT,
  resource_type VARCHAR(64),
  action VARCHAR(128),
  user_id BIGINT,
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
CREATE TABLE IF NOT EXISTS audit_logs (
  INDEX idx_match_project (project_id)
  INDEX idx_match_user (user_id),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  match_result JSON,
  project_id BIGINT,
  user_id BIGINT,
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
CREATE TABLE IF NOT EXISTS match_logs (
