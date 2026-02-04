Write-Host "Starting All Services..." -ForegroundColor Cyan

$pidFile = ".\.zst_pids"
if (Test-Path $pidFile) {
    Remove-Item $pidFile
}

# Helper to log PID
function Add-Pid ($process) {
    if ($process) {
        $process.Id | Out-File -FilePath $pidFile -Append -Encoding ascii
    }
}

# 1. Start Python AI Service
Write-Host "Starting Python AI Service (Port 8000)..." -ForegroundColor Green

# Use python -m uvicorn which is more robust than calling uvicorn.exe directly
$aiJob = Start-Process -FilePath "python" -ArgumentList "-m", "uvicorn", "app.main:app", "--port", "8000" -WorkingDirectory ".\ai" -PassThru
Add-Pid $aiJob

# 2. Start Frontend Dev Server
Write-Host "Starting Frontend (Port 3001)..." -ForegroundColor Green

# Attempt to resolve npm location, covering cases where PATH has unexpanded variables
$npmPath = "npm.cmd"
if ($null -ne $env:NODE_HOME -and (Test-Path "$env:NODE_HOME\npm.cmd")) {
    $npmPath = "$env:NODE_HOME\npm.cmd"
}
# Fallback: check standard paths if not found
if (-not (Get-Command $npmPath -ErrorAction SilentlyContinue) -and -not (Test-Path $npmPath)) {
     if (Test-Path "C:\Program Files\nodejs\npm.cmd") { $npmPath = "C:\Program Files\nodejs\npm.cmd" }
}

Write-Host "Using NPM at: $npmPath" -ForegroundColor Gray

# Verify npm exists before trying to start
if (-not (Get-Command $npmPath -ErrorAction SilentlyContinue) -and -not (Test-Path $npmPath)) {
    Write-Host "CRITICAL ERROR: Cannot find 'npm.cmd'. Please ensure Node.js is installed and in your PATH." -ForegroundColor Red
    Write-Host "Searched at: $npmPath (and system PATH)" -ForegroundColor Gray
    Write-Host "Press any key to exit..."
    $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
    exit 1
}

$frontendJob = Start-Process -FilePath $npmPath -ArgumentList "run", "dev" -WorkingDirectory ".\frontend" -PassThru
Add-Pid $frontendJob

# 3. Start Backend
Write-Host "Starting Java Backend (Port 8080)..." -ForegroundColor Green
# Using cmd /k to keep window open if it crashes, also helps capturing the top-level PID
$backendJob = Start-Process -FilePath "cmd.exe" -ArgumentList "/k", " title ZST-Backend && cd backend && mvn spring-boot:run" -PassThru
Add-Pid $backendJob

Write-Host "Services started!" -ForegroundColor Cyan
Write-Host "PIDs saved to $pidFile" -ForegroundColor Gray
Write-Host "Run 'stop-all.bat' to stop these specific processes." -ForegroundColor Yellow
