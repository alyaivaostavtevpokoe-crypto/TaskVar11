@echo off
setlocal
cd /d "%~dp0"
chcp 65001 <nul >nul
call gradlew.bat bootJar --quiet <nul
if errorlevel 1 exit /b 1
set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "build\libs\TaskVar10.jar"
