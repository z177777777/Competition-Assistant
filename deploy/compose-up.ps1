# Helper to bring up docker compose stack for development
param(
  [string]$composeFile = "deploy/docker-compose.yml.example"
)
Write-Host "Bringing up compose stack..."
docker-compose -f $composeFile up -d
