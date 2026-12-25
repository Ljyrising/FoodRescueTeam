@echo off
rem Eazytec is pleased to support the open source community by making CPF-KMP-CMP available.
rem Copyright (C) 2026 Eazytec. All rights reserved.
rem
rem Licensed under the Apache License, Version 2.0 (the "License");
rem you may not use this file except in compliance with the License.
rem You may obtain a copy of the License at
rem
rem      http://www.apache.org/licenses/LICENSE-2.0
rem
rem Unless required by applicable law or agreed to in writing, software
rem distributed under the License is distributed on an "AS IS" BASIS,
rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
rem See the License for the specific language governing permissions and
rem limitations under the License.

setlocal EnableDelayedExpansion
rem harmony-runscript-timing-v11
REM Run OHOS app on Windows (no debug / LLDB)
REM Usage: runOhosApp-Win.bat [options] [PLATFORM] [TARGET_ID]
REM   Options: -b BUNDLE -a ABILITY -p LOCAL_OHOS_PATH
REM   Example: runOhosApp-Win.bat ohosArm64 127.0.0.1:5555

set DEFAULT_PLATFORM=ohosArm64
set DEFAULT_TARGET_ID=127.0.0.1:5555
set DEFAULT_BUNDLE_NAME=com.example.harmonyapp
set DEFAULT_ABILITY_NAME=EntryAbility
set BUNDLE_NAME=%DEFAULT_BUNDLE_NAME%
set ABILITY_NAME=%DEFAULT_ABILITY_NAME%
set BUILD_MODE=debug
set DEBUG_MODE=attach
set LOCAL_OHOS_PATH=
set PLATFORM=
set TARGET_ID=

REM Parse options (supports options in any position, e.g. ohosArm64 62Q0226107024702 -m release)
:parse
if "%~1"=="" goto done_parse
if "%~1"=="-m" (set "BUILD_MODE=%~2" & shift & shift & goto parse)
if "%~1"=="-b" (set "BUNDLE_NAME=%~2" & shift & shift & goto parse)
if "%~1"=="-a" (set "ABILITY_NAME=%~2" & shift & shift & goto parse)
if "%~1"=="-d" (set "DEBUG_MODE=%~2" & shift & shift & goto parse)
if "%~1"=="-p" (set "LOCAL_OHOS_PATH=%~2" & shift & shift & goto parse)
if "%~1"=="-h" goto show_help
REM Positional: first=PLATFORM, second=TARGET_ID
if "!PLATFORM!"=="" (set "PLATFORM=%~1") else if "!TARGET_ID!"=="" (set "TARGET_ID=%~1")
shift
goto parse
:done_parse
if "!PLATFORM!"=="" set "PLATFORM=%DEFAULT_PLATFORM%"
if "!TARGET_ID!"=="" set "TARGET_ID=%DEFAULT_TARGET_ID%"

REM Record script start time (epoch ms for elapsed calculation)
set "START_TIME=0"
set "HAP_START_TIME=0"
set "LAUNCH_START_TIME=0"
set "END_TIME=0"
call :record_epoch_ms START_TIME

echo Run environment configuration:
echo   - Platform: %PLATFORM%
echo   - Device: %TARGET_ID%
echo   - Build mode: %BUILD_MODE%
echo   - Debug mode: %DEBUG_MODE%
echo   - Bundle: %BUNDLE_NAME%
echo   - Ability: %ABILITY_NAME%
if not "%LOCAL_OHOS_PATH%"=="" echo   - External OHOS path: %LOCAL_OHOS_PATH%
echo ------------------------------------------------------------

REM ====================== [2. Environment Path and SDK Configuration] ======================
REM DevEco/SDK path: OHOS_SDK_HOME env or default Windows location
if "%DEVECO_PATH%"=="" (
  if exist "C:\Program Files\Huawei\DevEco Studio" (
    set "DEVECO_PATH=C:\Program Files\Huawei\DevEco Studio"
  ) else if exist "D:\Program Files\Huawei\DevEco Studio" (
    set "DEVECO_PATH=D:\Program Files\Huawei\DevEco Studio"
  ) else (
    echo Error: DevEco Studio not found. Set OHOS_SDK_HOME or install to default path.
    exit /b 1
  )
)
echo DevEco Studio Path: %DEVECO_PATH%
echo Checking environment configuration...

set "MIN_VERSION=6.0.0"
set "PRODUCT_INFO=%DEVECO_PATH%\product-info.json"
if exist "%PRODUCT_INFO%" (
  for /f "tokens=*" %%v in ('powershell -NoProfile -Command "(Get-Content '%PRODUCT_INFO%' | ConvertFrom-Json).version"') do set "CURRENT_VERSION=%%v"
) else (
  echo Warning: product-info.json not found, skipping version check.
  set "CURRENT_VERSION=unknown"
)

if not "%CURRENT_VERSION%"=="unknown" (
  echo Current DevEco version: %CURRENT_VERSION%
  echo Minimum required version: %MIN_VERSION%
  for /f "tokens=1,2 delims=." %%a in ("%CURRENT_VERSION%") do (
    set "CUR_MAJOR=%%a"
    set "CUR_MINOR=%%b"
  )
  for /f "tokens=1,2 delims=." %%a in ("%MIN_VERSION%") do (
    set "REQ_MAJOR=%%a"
    set "REQ_MINOR=%%b"
  )
  if !CUR_MAJOR! lss !REQ_MAJOR! (
    echo -------------------------------------------------------
    echo Error: DevEco version is too low!
    echo Current version: %CURRENT_VERSION%
    echo Minimum required: %MIN_VERSION%+
    echo Please upgrade DevEco Studio and run this script again.
    echo -------------------------------------------------------
    exit /b 5
  )
  if !CUR_MAJOR! equ !REQ_MAJOR! if !CUR_MINOR! lss !REQ_MINOR! (
    echo -------------------------------------------------------
    echo Error: DevEco version is too low!
    echo Current version: %CURRENT_VERSION%
    echo Minimum required: %MIN_VERSION%+
    echo Please upgrade DevEco Studio and run this script again.
    echo -------------------------------------------------------
    exit /b 5
  )
  echo DevEco version meets requirements (%CURRENT_VERSION%)
)

set "HDC_BIN=%DEVECO_PATH%\sdk\default\openharmony\toolchains\hdc.exe"
set "DEVECO_SDK_HOME=%DEVECO_PATH%\sdk"
set "PATH=%DEVECO_PATH%\jbr\bin;%DEVECO_PATH%\tools\node;%DEVECO_PATH%\tools\ohpm\bin;%DEVECO_PATH%\tools\hvigor\bin;%DEVECO_SDK_HOME%;%PATH%"

if not exist "%HDC_BIN%" (
  echo Error: hdc not found at %HDC_BIN%
  exit /b 1
)

"%HDC_BIN%" -t %TARGET_ID% shell aa force-stop %BUNDLE_NAME% 2>nul
echo [Harmony-Debug-Pipeline] Prep: hdc force-stop %BUNDLE_NAME% (ignore errors if not running)

REM Harmony run config: passed from IDE (Kotlin reads local.properties); defaults for CLI.
if not "%LOCAL_OHOS_PATH%"=="" (
  set "HARMONY_APP_DIR=%LOCAL_OHOS_PATH%"
) else (
  set "HARMONY_APP_DIR=harmonyApp"
)
if not defined OHOS_KMP_RUN_GRADLE_MODULE set "OHOS_KMP_RUN_GRADLE_MODULE=composeApp"
if "%BUILD_MODE%"=="release" (
  if not defined OHOS_KMP_RUN_PUBLISH_TASK set "OHOS_KMP_RUN_PUBLISH_TASK=publishReleaseBinariesToHarmonyApp"
) else (
  if not defined OHOS_KMP_RUN_PUBLISH_TASK set "OHOS_KMP_RUN_PUBLISH_TASK=publishDebugBinariesToHarmonyApp"
)
if not defined OHOS_KMP_RUN_GRADLE_TASK set "OHOS_KMP_RUN_GRADLE_TASK=:%OHOS_KMP_RUN_GRADLE_MODULE%:%OHOS_KMP_RUN_PUBLISH_TASK%"
if not defined OHOS_KMP_RUN_ENTRY_MODULE set "OHOS_KMP_RUN_ENTRY_MODULE=entry"

call :try_skip_deploy
set "SKIP_DEPLOY_RC=!ERRORLEVEL!"
if !SKIP_DEPLOY_RC! equ 1 exit /b 0
if !SKIP_DEPLOY_RC! gtr 1 exit /b !SKIP_DEPLOY_RC!

REM DevEco's bundled JBR is Java 25. It is on PATH for hdc/ohpm/hvigor, but Gradle 8.9
REM crashes on it with the message "25.0.2". Gradle must use JDK 17-22.
call :resolve_gradle_java_home
if not defined GRADLE_JAVA_HOME (
  echo Error: Gradle cannot run on DevEco's bundled JBR ^(Java 25^).
  echo The build stops immediately and the only message is "25.0.2".
  echo Install JDK 17 or 21, or set JAVA_HOME to that JDK, then run Debug again.
  echo DevEco JBR stays on PATH for hdc, ohpm, and hvigor.
  exit /b 1
)
set "JAVA_HOME=%GRADLE_JAVA_HOME%"
echo [Harmony-Debug-Pipeline] Build: Gradle JVM JAVA_HOME=%JAVA_HOME% ^(DevEco JBR is not used for Gradle^)

REM ====================== Gradle Build ======================
echo [Harmony-Debug-Pipeline] Build: Gradle KMP %OHOS_KMP_RUN_GRADLE_TASK% (mode=%BUILD_MODE%; first run slower, later incremental)
echo Working path: %CD%
echo   - KMP module: %OHOS_KMP_RUN_GRADLE_MODULE%
echo   - Publish task: %OHOS_KMP_RUN_PUBLISH_TASK%
echo Building OpenHarmony (%PLATFORM%)...

if "%PLATFORM%"=="ohosArm64" goto gradle_ohos_build
if "%PLATFORM%"=="ohosX86_64" goto gradle_ohos_build
echo Error: Unsupported platform '%PLATFORM%'
exit /b 4

:gradle_ohos_build
if not "%LOCAL_OHOS_PATH%"=="" (
  call gradlew.bat %OHOS_KMP_RUN_GRADLE_TASK% -PharmonyAppPath="%LOCAL_OHOS_PATH%"
) else (
  call gradlew.bat %OHOS_KMP_RUN_GRADLE_TASK%
)

echo [Harmony-Debug-Pipeline] Build: KMP publish finished  next hvigor HAP (incremental builds may be faster)
echo   - OHOS entry module: %OHOS_KMP_RUN_ENTRY_MODULE%
REM SO packaging end time / HAP build start time
call :record_epoch_ms HAP_START_TIME

REM ====================== HAP build ======================
if not exist "%HARMONY_APP_DIR%" (
  echo Error: harmonyApp directory not found: %HARMONY_APP_DIR%
  exit /b 4
)

cd /d "%HARMONY_APP_DIR%"
echo Switched to harmonyApp directory: %CD%
echo Running Hvigor HAP packaging (buildMode=%BUILD_MODE%)...
REM ohpm install / hvigor --sync are not run here: HarmonyOS Sync handles them (project open, Sync button).

set "HVIGOR_ERR=0"
if "%BUILD_MODE%"=="release" (
  set "HVIGOR_LOG=%TEMP%\hvigor_asm_%RANDOM%_%RANDOM%.log"
  call node "%DEVECO_PATH%\tools\hvigor\bin\hvigorw.js" --mode module -p module=%OHOS_KMP_RUN_ENTRY_MODULE% -p product=default -p buildMode=release -p requiredDeviceType=phone assembleHap compileNative --analyze=normal --parallel --incremental --daemon > "!HVIGOR_LOG!" 2>&1
  if errorlevel 1 set "HVIGOR_ERR=1"
  type "!HVIGOR_LOG!"
  findstr /I /C:"BUILD FAILED" "!HVIGOR_LOG!" >nul && set "HVIGOR_ERR=1"
) else (
  set "HVIGOR_LOG=%TEMP%\hvigor_asm_%RANDOM%_%RANDOM%.log"
  call node "%DEVECO_PATH%\tools\hvigor\bin\hvigorw.js" --mode module -p module=%OHOS_KMP_RUN_ENTRY_MODULE%@default -p product=default -p buildMode=debug -p requiredDeviceType=phone assembleHap --analyze=normal --parallel --incremental --daemon > "!HVIGOR_LOG!" 2>&1
  if errorlevel 1 set "HVIGOR_ERR=1"
  type "!HVIGOR_LOG!"
  findstr /I /C:"BUILD FAILED" "!HVIGOR_LOG!" >nul && set "HVIGOR_ERR=1"
)
if "!HVIGOR_ERR!"=="1" (
  echo.
  echo Error: Hvigor assembleHap failed ^(BUILD FAILED in log or non-zero exit; node may still report 0^).
  del "!HVIGOR_LOG!" 2>nul
  exit /b 1
)
del "!HVIGOR_LOG!" 2>nul

echo [Harmony-Debug-Pipeline] Build: HAP assemble finished

REM ====================== Install HAP ======================
set "HAP_DIR=%OHOS_KMP_RUN_ENTRY_MODULE%\build\default\outputs\default"
set "SIGNED_HAP=%OHOS_KMP_RUN_ENTRY_MODULE%-default-signed.hap"
set "HAP_FILE=%HAP_DIR%\%SIGNED_HAP%"

if not exist "%HAP_FILE%" (
  echo Error: Signed HAP package not found!
  echo.
  echo Expected path: %HARMONY_APP_DIR%\%HAP_DIR%\%SIGNED_HAP%
  echo.
  echo Possible causes: build not done, build failed, or HAP not signed.
  echo Suggested: check build logs, verify signing in DevEco Studio.
  exit /b 6
)

set DEVICE_FOUND=
for /f "delims=" %%i in ('"%HDC_BIN%" list targets 2^>nul') do echo %%i | findstr /C:"%TARGET_ID%" >nul && set DEVICE_FOUND=1
if not defined DEVICE_FOUND (
  echo Error: Device %TARGET_ID% is offline!
  exit /b 5
)

echo [Harmony-Debug-Pipeline] Install: bm install signed HAP (may uninstall/reinstall if a prior install failed)
echo Pushing and installing HAP...
echo   - Device: %TARGET_ID%
set "REMOTE_HAP_DIR=/data/local/tmp/debug_install"
set "REMOTE_HAP_PATH=%REMOTE_HAP_DIR%/%SIGNED_HAP%"
"%HDC_BIN%" -t %TARGET_ID% shell mkdir -p %REMOTE_HAP_DIR%
"%HDC_BIN%" -t %TARGET_ID% file send "%HAP_FILE%" %REMOTE_HAP_DIR%

set "INSTALL_LOG=%TEMP%\ohos_kmp_bm_install_%RANDOM%.log"
"%HDC_BIN%" -t %TARGET_ID% shell bm install -p "%REMOTE_HAP_PATH%" > "%INSTALL_LOG%" 2>&1
set "INSTALL_RC=!ERRORLEVEL!"
findstr /I /C:"fail" /C:"error" "%INSTALL_LOG%" >nul 2>&1
set "INSTALL_TEXT=!ERRORLEVEL!"
set "INSTALL_OK=1"
if not "!INSTALL_RC!"=="0" set "INSTALL_OK=0"
if not "!INSTALL_TEXT!"=="1" set "INSTALL_OK=0"

if "!INSTALL_OK!"=="0" (
  echo Install failed detected, uninstalling and reinstalling...
  "%HDC_BIN%" -t %TARGET_ID% shell bm uninstall -n %BUNDLE_NAME% >nul 2>&1
  timeout /t 5 /nobreak >nul
  "%HDC_BIN%" -t %TARGET_ID% shell bm install -p "%REMOTE_HAP_PATH%" > "%INSTALL_LOG%" 2>&1
  set "INSTALL_RC=!ERRORLEVEL!"
  findstr /I /C:"fail" /C:"error" "%INSTALL_LOG%" >nul 2>&1
  set "INSTALL_TEXT=!ERRORLEVEL!"
  set "INSTALL_OK=1"
  if not "!INSTALL_RC!"=="0" set "INSTALL_OK=0"
  if not "!INSTALL_TEXT!"=="1" set "INSTALL_OK=0"
  timeout /t 5 /nobreak >nul
)

type "%INSTALL_LOG%"
if "!INSTALL_OK!"=="1" (
  echo [Harmony-Deploy-Snapshot] install-ok
) else (
  echo [Harmony-Debug-Pipeline] Install failed - deploy snapshot not recorded.
)
del "%INSTALL_LOG%" 2>nul

REM ====================== Launch App ======================
echo [Harmony-Debug-Pipeline] Run: aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE% (DEBUG_MODE=%DEBUG_MODE%; debug uses -D)
"%HDC_BIN%" -t %TARGET_ID% shell rm -rf %REMOTE_HAP_DIR%
timeout /t 1 /nobreak >nul
echo Launching app...
echo   If device screen is locked, please unlock it manually.
echo.
call :record_epoch_ms LAUNCH_START_TIME
if "%DEBUG_MODE%"=="debug" (
  echo   Debug mode, starting with -D flag
  "%HDC_BIN%" -t %TARGET_ID% shell aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE% -D
) else (
  echo   Attach mode, starting without -D flag
  "%HDC_BIN%" -t %TARGET_ID% shell aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE%
)

call :record_epoch_ms END_TIME

echo ------------------------------------------------------------
echo Build, install and app launch completed!
echo.
echo App info:
echo   - Bundle: %BUNDLE_NAME%
echo   - Device: %TARGET_ID%
call :emit_phase_times
echo ------------------------------------------------------------
exit /b 0

:record_epoch_ms
for /f "delims=" %%t in ('powershell -NoProfile -Command "[long]([DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds())"') do set "%~1=%%t"
exit /b 0

:emit_phase_times
if not defined START_TIME set "START_TIME=0"
if not defined HAP_START_TIME set "HAP_START_TIME=0"
if not defined LAUNCH_START_TIME set "LAUNCH_START_TIME=!HAP_START_TIME!"
if not defined END_TIME set "END_TIME=0"
call :emit_one_timing "SO build time" !HAP_START_TIME! !START_TIME!
call :emit_one_timing "HAP package and push time" !LAUNCH_START_TIME! !HAP_START_TIME!
call :emit_one_timing "App launch time" !END_TIME! !LAUNCH_START_TIME!
call :emit_one_timing "Total time" !END_TIME! !START_TIME!
exit /b 0

:try_skip_deploy
if "!OHOS_KMP_RUN_FORCE_FULL_BUILD!"=="1" exit /b 0
if not "!OHOS_KMP_SKIP_DEPLOY!"=="1" exit /b 0
echo [Harmony-Debug-Pipeline] Run: skip deploy (DevEco gate - skip Gradle, hvigor, install)
echo [Harmony-Debug-Pipeline] No changes were detected on the selected modules. The app will start directly. You can also reinstall the modules: reinstall
set "DEVICE_FOUND="
for /f "delims=" %%i in ('"%HDC_BIN%" list targets 2^>nul') do echo %%i | findstr /C:"%TARGET_ID%" >nul && set DEVICE_FOUND=1
if not defined DEVICE_FOUND (
  echo Error: Device %TARGET_ID% is offline!
  exit /b 5
)
echo [Harmony-Debug-Pipeline] Run: aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE% (DEBUG_MODE=%DEBUG_MODE%; debug uses -D)
echo   - Executing aa start (launch app)...
call :record_epoch_ms LAUNCH_START_TIME
set "AA_START_LOG=%TEMP%\ohos_kmp_aa_start_%RANDOM%.log"
if "%DEBUG_MODE%"=="debug" (
  "%HDC_BIN%" -t %TARGET_ID% shell aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE% -D > "!AA_START_LOG!" 2>&1
) else (
  "%HDC_BIN%" -t %TARGET_ID% shell aa start -a %ABILITY_NAME% -b %BUNDLE_NAME% -m %OHOS_KMP_RUN_ENTRY_MODULE% > "!AA_START_LOG!" 2>&1
)
set "AA_START_RC=!ERRORLEVEL!"
findstr /C:"10106102" /C:"screen is locked" "!AA_START_LOG!" >nul 2>&1
if not errorlevel 1 (
  echo Error: Device screen is locked!
  type "!AA_START_LOG!"
  del "!AA_START_LOG!" 2>nul
  rem RC 1 is reserved: skip-deploy success signal to caller after :try_skip_deploy
  exit /b 2
)
findstr /I /C:"fail" /C:"error" /C:"not install" /C:"not found" /C:"does not exist" /C:"unable to" "!AA_START_LOG!" >nul 2>&1
set "AA_START_FAIL=!ERRORLEVEL!"
if not "!AA_START_RC!"=="0" set "AA_START_FAIL=0"
if "!AA_START_FAIL!"=="0" (
  echo [Harmony-Debug-Pipeline] Skip deploy: aa start did not succeed; falling back to full build and install.
  type "!AA_START_LOG!"
  del "!AA_START_LOG!" 2>nul
  exit /b 0
)
del "!AA_START_LOG!" 2>nul
call :record_epoch_ms END_TIME
echo ------------------------------------------------------------
echo Build, install and app launch completed!
echo.
echo App info:
echo   - Bundle: %BUNDLE_NAME%
echo   - Device: %TARGET_ID%
call :emit_one_timing "SO build time" !START_TIME! !START_TIME!
call :emit_one_timing "HAP package and push time" !START_TIME! !START_TIME!
call :emit_one_timing "App launch time" !END_TIME! !LAUNCH_START_TIME!
call :emit_one_timing "Total time" !END_TIME! !START_TIME!
echo.
echo App running (click Stop button to end)...
echo.
exit /b 1

:emit_one_timing
rem cmd set /a is 32-bit; epoch ms exceeds that — compute delta in PowerShell
set "PHASE_LABEL=%~1"
set "PHASE_END=%~2"
set "PHASE_START=%~3"
if not defined PHASE_END set "PHASE_END=0"
if not defined PHASE_START set "PHASE_START=0"
powershell -NoProfile -Command "& {$end=[long]$env:PHASE_END; $start=[long]$env:PHASE_START; $e=$end-$start; if($e -lt 0){$e=0}; $sec=[math]::Floor($e/1000); $ms=$e %% 1000; Write-Output ('  - ' + $env:PHASE_LABEL + ': ' + $sec + ' s ' + $ms + ' ms')}"
exit /b 0

:show_help
echo Usage: %~nx0 [options] [PLATFORM] [TARGET_ID]
echo.
echo Parameters:
echo   PLATFORM    Build platform (default: %DEFAULT_PLATFORM%)
echo   TARGET_ID   Device ID (default: %DEFAULT_TARGET_ID%)
echo.
echo Options:
echo   -m MODE    Build mode: debug or release (default: debug)
echo   -b BUNDLE   Set bundle name (current: %DEFAULT_BUNDLE_NAME%)
echo   -a ABILITY  Set Ability name (current: %DEFAULT_ABILITY_NAME%)
echo   -d MODE     Debug mode: debug or attach (default: attach)
echo   -p PATH     Set external OHOS project path (localOhosPath)
echo   -h          Show this help
echo.
echo Examples:
echo   %~nx0 ohosArm64 127.0.0.1:5555
echo   %~nx0 -m release
echo   %~nx0 -b com.test.app -a MainAbility
echo   %~nx0 -p D:\path\to\external\ohos\project
exit /b 0

:resolve_gradle_java_home
set "GRADLE_JAVA_HOME="
set "GRADLE_JDK_RANK=9"
if defined JAVA_HOME call :consider_gradle_jdk "%JAVA_HOME%"
if "!GRADLE_JDK_RANK!"=="0" exit /b 0
for %%R in (
  "C:\Program Files\Java"
  "C:\Program Files\Eclipse Adoptium"
  "C:\Program Files\Microsoft"
  "C:\Program Files\Amazon Corretto"
  "C:\Program Files\Zulu"
  "C:\Program Files\BellSoft"
  "%LOCALAPPDATA%\Programs\Eclipse Adoptium"
  "%USERPROFILE%\.jdks"
) do (
  if exist "%%~R\bin\java.exe" call :consider_gradle_jdk "%%~fR"
  if exist "%%~R\" for /d %%D in ("%%~R\*") do call :consider_gradle_jdk "%%~fD"
)
exit /b 0

:consider_gradle_jdk
set "CANDIDATE=%~1"
if "%CANDIDATE%"=="" exit /b 0
if not exist "%CANDIDATE%\bin\java.exe" exit /b 0
for %%I in ("%CANDIDATE%") do set "CANDIDATE_FULL=%%~fI"
for %%I in ("%DEVECO_PATH%\jbr") do set "JBR_FULL=%%~fI"
if /I "%CANDIDATE_FULL%"=="%JBR_FULL%" exit /b 0
set "JAVA_SPEC="
for /f "tokens=3" %%v in ('"%CANDIDATE%\bin\java.exe" -version 2^>^&1') do (
  if not defined JAVA_SPEC set "JAVA_SPEC=%%~v"
)
if not defined JAVA_SPEC exit /b 0
set "JAVA_MAJOR="
for /f "tokens=1,2 delims=." %%a in ("%JAVA_SPEC%") do (
  if "%%a"=="1" (set "JAVA_MAJOR=%%b") else (set "JAVA_MAJOR=%%a")
)
set "THIS_RANK=9"
if "%JAVA_MAJOR%"=="21" set "THIS_RANK=0"
if "%JAVA_MAJOR%"=="17" set "THIS_RANK=1"
if "%JAVA_MAJOR%"=="22" set "THIS_RANK=2"
if "%JAVA_MAJOR%"=="20" set "THIS_RANK=3"
if "%JAVA_MAJOR%"=="19" set "THIS_RANK=3"
if "%JAVA_MAJOR%"=="18" set "THIS_RANK=3"
if "%THIS_RANK%"=="9" exit /b 0
if %THIS_RANK% LSS %GRADLE_JDK_RANK% (
  set "GRADLE_JAVA_HOME=%CANDIDATE%"
  set "GRADLE_JDK_RANK=%THIS_RANK%"
)
exit /b 0
