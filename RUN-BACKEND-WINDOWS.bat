@echo off
setlocal
cd /d "%~dp0backend"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven command was not found.
  echo You can open backend\pom.xml as a Maven project in NetBeans instead.
  echo The offline browser preview does not need Maven or the Java backend.
  pause
  exit /b 1
)
echo Checking Java and Maven...
java -version
mvn -v
echo Starting CampusSphere API on http://localhost:8080
mvn spring-boot:run
pause
