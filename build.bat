@echo off
setlocal
set "ROOT=%~dp0"
set "EVENT_DIR=%ROOT%src\main\java\ru\server\gianthouse\event"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$d='%EVENT_DIR%'; $p=Get-ChildItem -Path $d -Filter 'EventManager.java.part*' | Sort-Object Name; $s=''; foreach($f in $p){$s += [System.IO.File]::ReadAllText($f.FullName)}; [System.IO.File]::WriteAllText((Join-Path $d 'EventManager.java'),$s)"
if errorlevel 1 exit /b 1
cd /d "%ROOT%"
call mvn clean package
if errorlevel 1 exit /b %errorlevel%
echo Built: target\RonexEvent-1.1.0.jar
endlocal
