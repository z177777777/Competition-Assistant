-- V3 migration copied into backend resources
CREATE TABLE IF NOT EXISTS projects (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id BIGINT,
  title VARCHAR(255),
  description TEXT,
  progress JSON,
  current_version_id BIGINT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_project_team (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS assets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT,
  filename VARCHAR(512),
  storage_path VARCHAR(1024),
  size BIGINT,
  checksum VARCHAR(128),
  uploader_id BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_assets_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS material_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  asset_id BIGINT,
  version_no INT,
  storage_path VARCHAR(1024),
  uploader_id BIGINT,
  change_log VARCHAR(512),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_material_asset (asset_id, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
