# 本地开发环境快速启动脚本（PowerShell）
# 功能：启动依赖容器 -> 等待 MySQL 可用 -> 执行 Flyway 迁移 -> 导入 seed 数据

param(
  [string]$composeFile = "deploy/docker-compose.yml.example",
  [string]$dbName = "zstdb",
  [string]$dbUser = "root",
  [string]$dbPassword = "securepassword",
  [int]$waitTimeoutSec = 180
)

Write-Host "Starting dependencies from $composeFile..."
docker-compose -f $composeFile up -d mysql redis minio

# 等待 MySQL 启动
$start = Get-Date
while ((Get-Date) - $start).TotalSeconds -lt $waitTimeoutSec {
  try {
    docker exec $(docker ps -q -f "ancestor=mysql:8.0") mysql -u$dbUser -p$dbPassword -e "SELECT 1;" > $null 2>&1
    if ($LASTEXITCODE -eq 0) { break }
  } catch {
  }
  Start-Sleep -Seconds 5
  Write-Host "Waiting for MySQL..."
}

if ((Get-Date) - $start).TotalSeconds -ge $waitTimeoutSec {
  Write-Error "MySQL did not become ready within timeout"
  exit 1
}

Write-Host "Running Flyway migrations (dockerized)..."
# 请确认你已设置环境变量 FLYWAY_URL/Flyway 用户密码，或者修改下面的 URL
$flywayUrl = "jdbc:mysql://localhost:3306/$dbName"
docker run --rm -v ${PWD}/db/migrations:/flyway/sql flyway/flyway:8.5 migrate -url=$flywayUrl -user=$dbUser -password=$dbPassword

Write-Host "Importing seed data..."
# 使用临时 mysql 客户端容器执行 seed
docker run --rm --network host -v ${PWD}/db/seeds:/seeds mysql:8.0 sh -c "mysql -h127.0.0.1 -P3306 -u$dbUser -p$dbPassword $dbName < /seeds/seed_data.sql"

Write-Host "Local dev environment ready. Start backend and frontend as needed."
