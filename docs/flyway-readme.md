Flyway 使用说明

- 迁移目录： db/migrations
- 运行方式：
  - 本地：使用脚本 scripts/dev-start.ps1（会调用 flyway docker 镜像）
  - CI：GitHub Actions deploy 流程中使用 flyway/flyway 镜像

- 注意：在 production 中请将数据库连接信息保存在 Secret 管理（GitHub Secrets / Vault），不要将凭证写入仓库。

- 拆分迁移策略：已将 DDL 拆分为 V1..V5 以便按功能逐步迁移与回滚控制。
