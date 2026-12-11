@echo off
setlocal
rem Log4j writes UTF-8 to the console.
chcp 65001 >nul 2>&1
cd /d "%~dp0"
for /d %%D in ("%ProgramFiles%\Microsoft\jdk-17*" "%ProgramFiles%\Eclipse Adoptium\jdk-17*") do if exist "%%~fD\bin\javac.exe" set "JAVA_HOME=%%~fD"
if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if errorlevel 1 goto failed
call gradlew.bat clean build
if errorlevel 1 goto failed
java -Dfile.encoding=UTF-8 -jar build\game\Rice.jar
if errorlevel 1 goto failed
exit /b 0
:failed
echo Please check JDK 17 and the message above.
pause
exit /b 1
