-- V2 migration copied into backend resources
CREATE TABLE IF NOT EXISTS competitions (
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

CREATE TABLE IF NOT EXISTS teams (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  competition_id BIGINT,
  name VARCHAR(255),
  leader_id BIGINT,
  status VARCHAR(32) DEFAULT 'OPEN',
  metadata JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_team_comp (competition_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_members (
  team_id BIGINT,
  user_id BIGINT,
  role_in_team VARCHAR(64),
  joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (team_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
