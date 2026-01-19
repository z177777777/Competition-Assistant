智赛通平台 - 本地快速启动与开发指南

1) 前提
- 已安装 Docker & Docker Compose
- 已安装 Java 17、Maven、Node.js

2) 本地快速启动（演示环境）
- 启动依赖服务：
  docker-compose -f deploy/docker-compose.yml.example up -d mysql redis minio
- 构建并运行 app（示例）
  # 后端
  cd backend
  mvn clean package -DskipTests
  docker build -t registry.example.com/zst/app:local .

  # AI service
  cd ai
  docker build -t registry.example.com/zst/ai:local .

  # 使用 docker-compose 启动全部服务
  docker-compose -f deploy/docker-compose.yml.example up -d

3) 数据库迁移
- 使用 Flyway：将 db/migrations 下脚本按版本执行或在 CI 中自动执行

4) 本地测试
- 打开 Swagger UI（开发模式）: http://localhost:8080/swagger-ui.html

5) CI/CD
- GitHub Actions 示例位于 .github/workflows/ci.yml

6) 目录说明
- docs/: 设计与 API 规范
- deploy/: 部署示例（docker compose, nginx, helm）
- db/: flyway migrations & seeds
- sprint_backlog/: 可导入 Jira 的任务 CSV

如需我生成更完整的 OpenAPI（包含所有接口细节）、Flyway 分版迁移（将全部 DDL 拆分为多版）或实际生成 Kubernetes manifests 并演练部署，请回复我将继续按顺序完成。
