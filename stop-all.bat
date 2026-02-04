@echo off
echo Stopping ZST services based on saved PIDs...

powershell -NoProfile -ExecutionPolicy Bypass -Command "& { if (Test-Path '.\.zst_pids') { $ids = Get-Content '.\.zst_pids'; foreach ($id in $ids) { Stop-Process -Id $id -Force -ErrorAction SilentlyContinue; Write-Host 'Stopped PID' $id }; Remove-Item '.\.zst_pids'; } else { Write-Host 'No PID file found.' -ForegroundColor Red; echo 'If you want to force kill all related processes, edit this script to uncomment the taskkill commands.'; } }"

echo.
echo Shutdown complete.
pause
