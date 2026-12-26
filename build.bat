@echo off
mvn clean package
if errorlevel 1 exit /b %errorlevel%
echo Built: target\RonexEvent-1.0.0.jar
