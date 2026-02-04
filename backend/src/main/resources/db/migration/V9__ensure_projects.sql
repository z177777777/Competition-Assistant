-- V9: Ensure every team has a project
INSERT INTO projects (team_id, title, description, progress)
SELECT id, CONCAT(name, ' - 项目空间'), '系统自动补全的项目空间', '0'
FROM teams
WHERE id NOT IN (SELECT team_id FROM projects WHERE team_id IS NOT NULL);
