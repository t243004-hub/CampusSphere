@echo off
setlocal
cd /d "%~dp0"
echo ===============================================
echo  CampusSphere - Local Browser Preview
echo ===============================================
where py >nul 2>nul
if not errorlevel 1 (
  echo Starting a local preview server with your existing Python installation...
  start "CampusSphere Preview Server" /min py -3 -m http.server 8765 --directory "%~dp0frontend"
  timeout /t 2 /nobreak >nul
  start "" "http://127.0.0.1:8765"
  echo.
  echo Preview: http://127.0.0.1:8765
  echo Keep the small server window running while using the preview.
  echo Press Ctrl+C in that server window to stop it.
  exit /b 0
)
where python >nul 2>nul
if not errorlevel 1 (
  echo Starting a local preview server with your existing Python installation...
  start "CampusSphere Preview Server" /min python -m http.server 8765 --directory "%~dp0frontend"
  timeout /t 2 /nobreak >nul
  start "" "http://127.0.0.1:8765"
  echo.
  echo Preview: http://127.0.0.1:8765
  exit /b 0
)
echo Python was not found. Opening the standalone HTML preview instead.
start "CampusSphere" "%~dp0frontend\index.html"
echo Some browser file-storage features may be limited when opened directly.
pause
