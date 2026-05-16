@echo off
setlocal EnableDelayedExpansion
title Student Management System - Auto Setup

set DISTRO=SMS-Ubuntu
set INSTALL_DIR=%SystemDrive%\WSL\SMS-Ubuntu
set PROJECT=/opt/student-management-system
set PORT=8080
set ROOTPASS=7507
set SEED_TAR=%TEMP%\sms-seed.tar
set MARKER=%TEMP%\sms_reboot_pending.txt
set EXEPATH=%TEMP%\sms_ubuntu_exe.txt

echo.
echo ================================================================
echo   Student Management System - WSL Auto Setup
echo   Distro: %DISTRO%   Root password: %ROOTPASS%
echo   Database: SQLite (no extra install needed)
echo ================================================================
echo.

REM ── Check Admin ──────────────────────────────────────────────────
net session >nul 2>&1
if %errorLevel% neq 0 goto :need_admin
echo [OK] Administrator confirmed.
goto :step1

:need_admin
echo [ERROR] Run as Administrator. Right-click start.bat then "Run as administrator".
pause
exit /b 1

REM ================================================================
REM STEP 1 - WSL Features
REM ================================================================
:step1
echo.
echo [STEP 1/5] Checking WSL features...
dism /online /get-featureinfo /featurename:Microsoft-Windows-Subsystem-Linux 2>nul | findstr /i "State : Enabled" >nul 2>&1
if %errorLevel% equ 0 goto :check_vmp2
if exist "%MARKER%" goto :post_reboot
goto :enable_wsl

:enable_wsl
echo [INFO] Enabling WSL features (one-time, needs reboot)...
dism.exe /online /enable-feature /featurename:Microsoft-Windows-Subsystem-Linux /all /norestart
dism.exe /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart
echo pending > "%MARKER%"
reg add "HKLM\Software\Microsoft\Windows\CurrentVersion\RunOnce" /v "SMSSetup" /t REG_SZ /d "cmd.exe /c \"%~f0\"" /f >nul 2>&1
echo.
echo [INFO] Restarting in 15s. Script will AUTO-CONTINUE after reboot.
timeout /t 15
shutdown /r /t 0
exit /b 0

:check_vmp2
dism /online /get-featureinfo /featurename:VirtualMachinePlatform 2>nul | findstr /i "State : Enabled" >nul 2>&1
if %errorLevel% equ 0 goto :post_reboot
dism.exe /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart
echo pending > "%MARKER%"
reg add "HKLM\Software\Microsoft\Windows\CurrentVersion\RunOnce" /v "SMSSetup" /t REG_SZ /d "cmd.exe /c \"%~f0\"" /f >nul 2>&1
timeout /t 10
shutdown /r /t 0
exit /b 0

:post_reboot
del "%MARKER%" >nul 2>&1
reg delete "HKLM\Software\Microsoft\Windows\CurrentVersion\RunOnce" /v "SMSSetup" /f >nul 2>&1
echo [OK] WSL features enabled.
wsl --set-default-version 2 >nul 2>&1

REM ================================================================
REM STEP 2 - SMS-Ubuntu distro
REM ================================================================
:step2
echo.
echo [STEP 2/5] Checking %DISTRO% distro...
wsl -d %DISTRO% --user root -- bash -c "exit 0" >nul 2>&1
if %errorLevel% equ 0 goto :step3
echo [INFO] %DISTRO% not found. Setting up now (one-time)...

REM ── Does Ubuntu-22.04 already exist? ──
wsl -d Ubuntu-22.04 --user root -- bash -c "exit 0" >nul 2>&1
if %errorLevel% equ 0 goto :export_ubuntu22

REM ── Does Ubuntu already exist? ──
wsl -d Ubuntu --user root -- bash -c "exit 0" >nul 2>&1
if %errorLevel% equ 0 goto :export_ubuntu_generic

REM ── No Ubuntu found — install via Microsoft official channel ──
goto :install_ubuntu

:export_ubuntu22
echo [INFO] Exporting Ubuntu-22.04 as base for %DISTRO%...
wsl --export Ubuntu-22.04 "%SEED_TAR%"
if %errorLevel% equ 0 goto :import_as_sms
echo [WARN] Export failed. Installing fresh.
goto :install_ubuntu

:export_ubuntu_generic
echo [INFO] Exporting existing Ubuntu as base for %DISTRO%...
wsl --export Ubuntu "%SEED_TAR%"
if %errorLevel% equ 0 goto :import_as_sms
echo [WARN] Export failed. Installing fresh.

:install_ubuntu
echo [INFO] Installing Ubuntu-22.04 via Microsoft official channel...
echo        Downloads ~100 MB from Microsoft. Please wait...
wsl --install -d Ubuntu-22.04 --no-launch
echo [INFO] Initializing Ubuntu without username prompt...
REM Find ubuntu2204.exe and run with --root flag (no username/password needed)
powershell -NoProfile -ExecutionPolicy Bypass -Command "$f=(Get-ChildItem 'C:\Program Files\WindowsApps' -Recurse -Filter 'ubuntu2204.exe' -EA SilentlyContinue | Select -First 1).FullName; if($f){$f | Out-File -FilePath '%EXEPATH%' -Encoding ascii -NoNewline}" >nul 2>&1
set UBUNTU_EXE=
if exist "%EXEPATH%" set /p UBUNTU_EXE=<"%EXEPATH%"
del "%EXEPATH%" >nul 2>&1
if defined UBUNTU_EXE goto :init_with_exe
REM Fallback: try running as root directly
wsl -d Ubuntu-22.04 --user root -- echo ok >nul 2>&1
if %errorLevel% equ 0 goto :ubuntu_ready
echo.
echo ================================================================
echo  ONE-TIME ACTION NEEDED:
echo  Ubuntu will open. Type any username, then any password (twice).
echo  After setup is done, CLOSE the Ubuntu window.
echo  Then run start.bat again.
echo ================================================================
echo.
wsl -d Ubuntu-22.04
goto :ubuntu_ready

:init_with_exe
"%UBUNTU_EXE%" install --root
echo [OK] Ubuntu initialized as root (no username needed).

:ubuntu_ready
wsl -d Ubuntu-22.04 --user root -- bash -c "echo root:%ROOTPASS% | chpasswd && echo OK"
echo [INFO] Exporting Ubuntu-22.04 to create %DISTRO%...
wsl --export Ubuntu-22.04 "%SEED_TAR%"
if %errorLevel% neq 0 goto :export_failed

:import_as_sms
if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
echo [INFO] Importing as %DISTRO%...
wsl --import %DISTRO% "%INSTALL_DIR%" "%SEED_TAR%" --version 2
if %errorLevel% neq 0 goto :import_failed
del "%SEED_TAR%" >nul 2>&1
wsl -d %DISTRO% --user root -- bash -c "echo root:%ROOTPASS% | chpasswd && echo OK" >nul 2>&1
echo [OK] %DISTRO% created. Root password: %ROOTPASS%
goto :step3

:export_failed
echo [ERROR] Could not export Ubuntu. Make sure Ubuntu is initialized.
pause
exit /b 1

:import_failed
echo [ERROR] wsl --import failed. Try running start.bat again after reboot.
pause
exit /b 1

REM ================================================================
REM STEP 3 - Java 17 + Maven
REM ================================================================
:step3
echo.
echo [STEP 3/5] Checking Java 17 inside %DISTRO%...
wsl -d %DISTRO% --user root -- bash -c "java -version 2>&1 | grep -qE '17|21'"
if %errorLevel% equ 0 goto :check_maven
echo [INFO] Installing Java 17 + Maven (2-4 min, one-time only)...
wsl -d %DISTRO% --user root -- bash -c "apt-get update -qq && apt-get install -y -qq openjdk-17-jdk maven curl && echo DONE"
if %errorLevel% neq 0 goto :java_failed
echo [OK] Java 17 and Maven installed.
goto :step4

:check_maven
wsl -d %DISTRO% --user root -- bash -c "mvn -version" >nul 2>&1
if %errorLevel% equ 0 goto :java_ok
echo [INFO] Installing Maven only...
wsl -d %DISTRO% --user root -- bash -c "apt-get install -y -qq maven && echo DONE"
goto :step4

:java_ok
echo [OK] Java and Maven already installed. Skipping.
goto :step4

:java_failed
echo [ERROR] Java install failed inside WSL. Check internet connection.
pause
exit /b 1

REM ================================================================
REM STEP 4 - Sync Project Files
REM ================================================================
:step4
echo.
echo [STEP 4/5] Syncing project files into %DISTRO%...
set "WINDIR=%~dp0"
if "%WINDIR:~-1%"=="\" set "WINDIR=%WINDIR:~0,-1%"
set "FWDPATH=%WINDIR:\=/%"
set "DRIVE=%FWDPATH:~0,1%"
set "RELPATH=%FWDPATH:~2%"
for /f %%L in ('wsl -d %DISTRO% --user root -- bash -c "echo %DRIVE% | tr A-Z a-z"') do set "LDRV=%%L"
set "WSLSRC=/mnt/%LDRV%%RELPATH%"
wsl -d %DISTRO% --user root -- bash -c "rm -rf %PROJECT% && cp -r '%WSLSRC%' %PROJECT% && chmod -R 777 %PROJECT% && echo [OK] Files synced."
if %errorLevel% neq 0 goto :sync_failed
goto :step5

:sync_failed
echo [ERROR] File sync failed. Path tried: %WSLSRC%
pause
exit /b 1

REM ================================================================
REM STEP 5 - Launch App
REM ================================================================
:step5
echo.
echo [STEP 5/5] Starting the application...
wsl -d %DISTRO% --user root -- bash -c "curl -sf http://localhost:%PORT%/api/admin/students > /dev/null 2>&1"
if %errorLevel% equ 0 goto :show_info
wsl -d %DISTRO% --user root -- bash -c "fuser -k %PORT%/tcp 2>/dev/null; exit 0"
timeout /t 1 /nobreak >nul
echo [INFO] Launching Spring Boot (first build: 3-5 min, after that: 30s)...
echo.
wsl -d %DISTRO% --user root -- bash -c "cd %PROJECT% && nohup mvn spring-boot:run > /tmp/sms.log 2>&1 &"
echo [INFO] Waiting for app to start...
set /a CNT=0

:wait_loop
timeout /t 5 /nobreak >nul
wsl -d %DISTRO% --user root -- bash -c "curl -sf http://localhost:%PORT%/api/admin/students > /dev/null 2>&1"
if %errorLevel% equ 0 goto :app_ready
set /a CNT=CNT+1
set /a SEC=CNT*5
echo        Still starting... (%SEC%s elapsed)
if %CNT% lss 36 goto :wait_loop
echo [WARN] Taking long. Check: wsl -d %DISTRO% --user root -- tail -50 /tmp/sms.log
goto :show_info

:app_ready
echo [OK] Application is READY!

:show_info
echo.
echo ================================================================
echo   APPLICATION IS RUNNING
echo ================================================================
echo.
echo   Admin Panel  : http://localhost:%PORT%
echo   Swagger UI   : http://localhost:%PORT%/swagger-ui.html
echo   Login        : admin / admin123
echo   WSL Distro   : %DISTRO%  (root pw: %ROOTPASS%)
echo   Database     : %PROJECT%/smsdb.db
echo.
echo   View logs : wsl -d %DISTRO% --user root -- tail -f /tmp/sms.log
echo   Stop app  : wsl -d %DISTRO% --user root -- bash -c "fuser -k %PORT%/tcp"
echo   WSL shell : wsl -d %DISTRO% --user root
echo.
start http://localhost:%PORT%
pause
