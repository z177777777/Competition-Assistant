CREATE TABLE IF NOT EXISTS knowledge (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  content TEXT,
  category VARCHAR(64),
  tags JSON,
  author_id BIGINT,
  views INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_knowledge_cat (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO knowledge (title, content, category, tags, author_id, views) VALUES
('数模竞赛论文写作指南', '这里是关于如何撰写高质量数学建模论文的详细指南...', '竞赛攻略', '["数学建模", "论文", "写作"]', 1, 1024),
('2025互联网+大赛备赛要点', '针对2025年的新规则，我们整理了以下备赛要点...', '经验分享', '["互联网+", "创业", "备赛"]', 1, 512),
('答辩PPT通用模板', '下载链接：...', '模板资源', '["PPT", "答辩", "通用"]', 1, 2048);
