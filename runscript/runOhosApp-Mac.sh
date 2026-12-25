#!/bin/bash
#
# Eazytec is pleased to support the open source community by making CPF-KMP-CMP available.
# Copyright (C) 2026 Eazytec. All rights reserved.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
#
set -e

# harmony-runscript-timing-v11

ohos_kmp_now_ms() {
    python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null \
        || echo $(( $(date +%s) * 1000 ))
}

# Record script start time (epoch ms)
START_TIME_MS=$(ohos_kmp_now_ms)

format_phase_duration_line() {
    local label="$1"
    local from_ms="$2"
    local to_ms="$3"
    local elapsed=$((to_ms - from_ms))
    if (( elapsed < 0 )); then
        elapsed=0
    fi
    local sec=$((elapsed / 1000))
    local ms=$((elapsed % 1000))
    echo -e "  - ${label}: ${sec} s ${ms} ms"
}

ohos_kmp_should_skip_deploy() {
    if [ "${OHOS_KMP_RUN_FORCE_FULL_BUILD:-}" = "1" ]; then
        return 1
    fi
    [ "${OHOS_KMP_SKIP_DEPLOY:-}" = "1" ]
}

ohos_kmp_run_skip_deploy() {
    echo "[Harmony-Debug-Pipeline] Run: skip deploy (DevEco gate — skip Gradle, hvigor, install)"
    echo "[Harmony-Debug-Pipeline] No changes were detected on the selected modules. The app will start directly. You can also reinstall the modules: reinstall"
    AVAILABLE_TARGETS=$("$HDC_BIN" list targets)
    if ! echo "$AVAILABLE_TARGETS" | grep -q "$TARGET_ID"; then
        echo -e "\033[31mError: Device $TARGET_ID is offline!\033[0m"
        exit 5
    fi
    local LAUNCH_START_TIME_MS LAUNCH_END_TIME_MS
    LAUNCH_START_TIME_MS=$(ohos_kmp_now_ms)
    echo "[Harmony-Debug-Pipeline] Run: aa start -a $ABILITY_NAME -b $BUNDLE_NAME -m $OHOS_KMP_RUN_ENTRY_MODULE (DEBUG_MODE=$DEBUG_MODE; debug uses -D)"
    echo "  -> Executing aa start (launch app)..."
    if [ "$DEBUG_MODE" = "debug" ]; then
        AA_START_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell aa start -a "$ABILITY_NAME" -b "$BUNDLE_NAME" -m "$OHOS_KMP_RUN_ENTRY_MODULE" -D 2>&1)
    else
        AA_START_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell aa start -a "$ABILITY_NAME" -b "$BUNDLE_NAME" -m "$OHOS_KMP_RUN_ENTRY_MODULE" 2>&1)
    fi
    LAUNCH_END_TIME_MS=$(ohos_kmp_now_ms)
    if echo "$AA_START_OUTPUT" | grep -q "10106102\|screen is locked"; then
        echo -e "\033[31mError: Device screen is locked!\033[0m"
        exit 1
    fi
    if echo "$AA_START_OUTPUT" | grep -qiE 'fail|error|not install|not found|does not exist|unable to'; then
        echo "[Harmony-Debug-Pipeline] Skip deploy: aa start did not succeed; falling back to full build and install."
        echo "$AA_START_OUTPUT"
        return 1
    fi
    echo "------------------------------------------------------------"
    echo -e "\033[32mBuild, install and app launch completed!\033[0m"
    echo -e "App info:"
    echo -e "  - Bundle: $BUNDLE_NAME"
    echo -e "  - Device: $TARGET_ID"
    format_phase_duration_line "SO build time" "$START_TIME_MS" "$START_TIME_MS"
    format_phase_duration_line "HAP package and push time" "$START_TIME_MS" "$START_TIME_MS"
    format_phase_duration_line "App launch time" "$LAUNCH_START_TIME_MS" "$LAUNCH_END_TIME_MS"
    format_phase_duration_line "Total time" "$START_TIME_MS" "$LAUNCH_END_TIME_MS"
    echo ""
    echo -e "\033[32m▶ App running (click Stop button to end)...\033[0m"
    echo ""
    return 0
}

# ====================== [1. Default Configuration and Parameter Parsing] ======================
DEFAULT_PLATFORM="ohosArm64"
DEFAULT_TARGET_ID="127.0.0.1:5555"
DEFAULT_BUNDLE_NAME="com.example.harmonyapp"
DEFAULT_ABILITY_NAME="EntryAbility"
LOCAL_OHOS_PATH=""

usage() {
    echo "Usage: $0 [options] [PLATFORM] [TARGET_ID]"
    echo ""
    echo "Parameters:"
    echo "  PLATFORM      Build platform (default: $DEFAULT_PLATFORM)"
    echo "  TARGET_ID     Device ID (default: $DEFAULT_TARGET_ID)"
    echo ""
    echo "Options:"
    echo "  -m MODE       Build mode: debug or release (default: debug)"
    echo "  -b BUNDLE     Set bundle name (current: $DEFAULT_BUNDLE_NAME)"
    echo "  -a ABILITY    Set Ability name (current: $DEFAULT_ABILITY_NAME)"
    echo "  -d MODE       Debug mode: debug or attach (default: attach)"
    echo "  -p PATH       Set external OHOS project path (localOhosPath)"
    echo "  -h            Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 ohosArm64 127.0.0.1:5555"
    echo "  $0 -m release                  # Release build"
    echo "  $0 -b com.test.app -a MainAbility"
    echo "  $0 -p /path/to/external/ohos/project"
    exit 0
}

# Preset variables
BUNDLE_NAME=$DEFAULT_BUNDLE_NAME
ABILITY_NAME=$DEFAULT_ABILITY_NAME
BUILD_MODE="debug"
DEBUG_MODE="attach"
RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m'   # No Color
# Parse options (supports options in any position, e.g. ohosArm64 62Q0226107024702 -m release)
POSITIONALS=()
while [[ $# -gt 0 ]]; do
    case $1 in
        -m) BUILD_MODE="$2"; shift 2 ;;
        -b) BUNDLE_NAME="$2"; shift 2 ;;
        -a) ABILITY_NAME="$2"; shift 2 ;;
        -d) DEBUG_MODE="$2"; shift 2 ;;
        -p) LOCAL_OHOS_PATH="$2"; shift 2 ;;
        -h) usage ;;
        -*)
            echo "Unknown option: $1"
            usage
            ;;
        *)
            POSITIONALS+=("$1")
            shift
            ;;
    esac
done

PLATFORM=${POSITIONALS[0]:-$DEFAULT_PLATFORM}
TARGET_ID=${POSITIONALS[1]:-$DEFAULT_TARGET_ID}

echo -e "\033[32m Run environment configuration:\033[0m"
echo "  - Platform: $PLATFORM"
echo "  - Device: $TARGET_ID"
echo "  - Build mode: $BUILD_MODE"
echo "  - Debug mode: $DEBUG_MODE"
echo "  - Bundle: $BUNDLE_NAME"
echo "  - Ability: $ABILITY_NAME"
if [ -n "$LOCAL_OHOS_PATH" ]; then
    echo "  - External OHOS path: $LOCAL_OHOS_PATH"
fi
echo "------------------------------------------------------------"

# --- Configuration ---
DEVECO_PATH="${DEVECO_PATH:-/Applications/DevEco-Studio.app}"
MIN_VERSION="6.0.0"
echo " DevEco Studio Path ${DEVECO_PATH}"
echo "Checking environment configuration..."

# 1. Check if DevEco exists
if [ ! -d "$DEVECO_PATH" ]; then
    echo " Error: DevEco Studio not found at $DEVECO_PATH."
    exit 1
fi

# 2. Get version (from Info.plist CFBundleShortVersionString)
# Output example: 5.0.3.406
CURRENT_VERSION=$(defaults read "$DEVECO_PATH/Contents/Info.plist" CFBundleShortVersionString)

echo "Current DevEco version: $CURRENT_VERSION"
echo "Minimum required version: $MIN_VERSION"
CUR_MAJOR=$(echo "$CURRENT_VERSION" | cut -d. -f1)
CUR_MINOR=$(echo "$CURRENT_VERSION" | cut -d. -f2)

REQ_MAJOR=$(echo "$MIN_VERSION" | cut -d. -f1)
REQ_MINOR=$(echo "$MIN_VERSION" | cut -d. -f2)

if [ "$CUR_MAJOR" -lt "$REQ_MAJOR" ] 2>/dev/null || \
   { [ "$CUR_MAJOR" -eq "$REQ_MAJOR" ] && [ "$CUR_MINOR" -lt "$REQ_MINOR" ]; }; then
echo "-------------------------------------------------------"
echo -e "${RED} Error: DevEco version is too low!${NC}"
echo -e "${RED}Current version: $CURRENT_VERSION${NC}"
echo -e "${RED}Minimum required: $MIN_VERSION+${NC}"
echo -e "${RED}Please upgrade DevEco Studio and run this script again.${NC}"
echo "-------------------------------------------------------"
exit 5
fi

echo "DevEco version meets requirements ($CURRENT_VERSION)"
# ====================== [2. Environment Path and SDK Configuration] ======================
DEVECO_HOME="${DEVECO_HOME:-$DEVECO_PATH/Contents}"
echo " ($DEVECO_HOME)"
HDC_BIN="$DEVECO_HOME/sdk/default/openharmony/toolchains/hdc"
export DEVECO_SDK_HOME="$DEVECO_HOME/sdk"
export PATH="$DEVECO_SDK_HOME:$DEVECO_HOME/jbr/Contents/Home/bin:$DEVECO_HOME/tools/node/bin:$DEVECO_HOME/tools/ohpm/bin:$DEVECO_HOME/tools/hvigor/bin:$PATH"
"$HDC_BIN" -t "$TARGET_ID" shell aa force-stop "$BUNDLE_NAME" >/dev/null 2>&1 || true
echo "[Harmony-Debug-Pipeline] Prep: hdc force-stop $BUNDLE_NAME (ignore errors if not running)"

# Harmony run config: passed from IDE (Kotlin reads local.properties); defaults for CLI.
if [ -n "$LOCAL_OHOS_PATH" ]; then
    HARMONY_APP_DIR="$LOCAL_OHOS_PATH"
else
    HARMONY_APP_DIR="harmonyApp"
fi
OHOS_KMP_RUN_GRADLE_MODULE="${OHOS_KMP_RUN_GRADLE_MODULE:-composeApp}"
if [ "$BUILD_MODE" = "release" ]; then
    OHOS_KMP_RUN_PUBLISH_TASK="${OHOS_KMP_RUN_PUBLISH_TASK:-publishReleaseBinariesToHarmonyApp}"
else
    OHOS_KMP_RUN_PUBLISH_TASK="${OHOS_KMP_RUN_PUBLISH_TASK:-publishDebugBinariesToHarmonyApp}"
fi
OHOS_KMP_RUN_GRADLE_TASK="${OHOS_KMP_RUN_GRADLE_TASK:-:${OHOS_KMP_RUN_GRADLE_MODULE}:${OHOS_KMP_RUN_PUBLISH_TASK}}"
OHOS_KMP_RUN_ENTRY_MODULE="${OHOS_KMP_RUN_ENTRY_MODULE:-entry}"
GRADLE_OHOS_ARGS=()
if [ -n "$LOCAL_OHOS_PATH" ]; then
    GRADLE_OHOS_ARGS=(-PharmonyAppPath="$LOCAL_OHOS_PATH")
fi

if ohos_kmp_should_skip_deploy; then
    if ohos_kmp_run_skip_deploy; then
        exit 0
    fi
fi

# DevEco Studio 26 ships JBR 25 and this script puts that java on PATH for hdc/ohpm/hvigor.
# IDE launches usually have no JAVA_HOME, so ./gradlew would run on JDK 25. Gradle 8.9's
# embedded Kotlin parser then throws IllegalArgumentException: 25.0.2 and the build exits
# in a few hundred milliseconds. Gradle must use JDK 17–22. Leave the JBR on PATH.
DEVECO_JBR_HOME="$DEVECO_HOME/jbr/Contents/Home"

java_spec_version() {
    local java_bin="$1"
    local line spec
    line=$("$java_bin" -version 2>&1 | head -n 1) || true
    spec=$(printf '%s\n' "$line" | sed -n 's/.* version "\([^"]*\)".*/\1/p')
    case "$spec" in
        1.*) printf '%s\n' "$spec" | cut -d. -f2 ;;
        "") ;;
        *) printf '%s\n' "$spec" | cut -d. -f1 ;;
    esac
}

java_home_is_gradle_ok() {
    local home="$1"
    [ -n "$home" ] || return 1
    [ -x "$home/bin/java" ] || return 1
    local home_real jbr_real
    home_real=$(cd "$home" 2>/dev/null && pwd -P) || home_real="$home"
    if [ -d "$DEVECO_JBR_HOME" ]; then
        jbr_real=$(cd "$DEVECO_JBR_HOME" 2>/dev/null && pwd -P) || jbr_real="$DEVECO_JBR_HOME"
        [ "$home_real" = "$jbr_real" ] && return 1
    fi
    local major
    major=$(java_spec_version "$home/bin/java")
    case "$major" in
        17|18|19|20|21|22) return 0 ;;
        *) return 1 ;;
    esac
}

pick_gradle_java_home() {
    if java_home_is_gradle_ok "${JAVA_HOME:-}"; then
        printf '%s\n' "$JAVA_HOME"
        return 0
    fi
    local v candidate d best best_rank
    best=""
    best_rank=99
    # Bash locals are visible to functions called from here. Prefer 21, then 17.
    remember_gradle_jdk() {
        local home="$1" major rank
        java_home_is_gradle_ok "$home" || return 0
        major=$(java_spec_version "$home/bin/java")
        case "$major" in
            21) rank=0 ;;
            17) rank=1 ;;
            22) rank=2 ;;
            *) rank=3 ;;
        esac
        if [ "$rank" -lt "$best_rank" ]; then
            best="$home"
            best_rank=$rank
        fi
    }
    if [ -x /usr/libexec/java_home ]; then
        for v in 21 17 22 20 19 18; do
            candidate=$(/usr/libexec/java_home -v "$v" 2>/dev/null) || candidate=""
            remember_gradle_jdk "$candidate"
            [ "$best_rank" -eq 0 ] && break
        done
    fi
    if [ "$best_rank" -ne 0 ]; then
        for d in /Library/Java/JavaVirtualMachines/*/Contents/Home \
                 "$HOME/Library/Java/JavaVirtualMachines/"*/Contents/Home \
                 /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
                 /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
                 /usr/local/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
                 /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home; do
            remember_gradle_jdk "$d"
            [ "$best_rank" -eq 0 ] && break
        done
    fi
    if [ -n "$best" ]; then
        printf '%s\n' "$best"
        return 0
    fi
    return 1
}

GRADLE_JAVA_HOME="$(pick_gradle_java_home)" || GRADLE_JAVA_HOME=""
if [ -z "$GRADLE_JAVA_HOME" ]; then
    echo -e "${RED}Error: Gradle cannot run on DevEco's bundled JBR (Java 25).${NC}"
    echo -e "${RED}The build stops immediately and the only message is \"25.0.2\".${NC}"
    echo "Install JDK 17 or 21, or set JAVA_HOME to that JDK, then run Debug again."
    echo "DevEco JBR stays on PATH for hdc, ohpm, and hvigor."
    exit 1
fi
export JAVA_HOME="$GRADLE_JAVA_HOME"
GRADLE_JAVA_MAJOR="$(java_spec_version "$JAVA_HOME/bin/java")"
echo "[Harmony-Debug-Pipeline] Build: Gradle JVM Java $GRADLE_JAVA_MAJOR at $JAVA_HOME (DevEco JBR is not used for Gradle)"

# ====================== [3. Gradle Build] ======================
echo "[Harmony-Debug-Pipeline] Build: Gradle KMP $OHOS_KMP_RUN_GRADLE_TASK (mode=$BUILD_MODE; first run slower, later incremental)"
echo "Working path: $(pwd)"
echo "  - KMP module: $OHOS_KMP_RUN_GRADLE_MODULE"
echo "  - Publish task: $OHOS_KMP_RUN_PUBLISH_TASK"
echo "Building OpenHarmony ARM64..."
if [ "$PLATFORM" = "ohosArm64" ]; then
    if [ -n "$LOCAL_OHOS_PATH" ]; then
        echo "Using external OHOS path: $LOCAL_OHOS_PATH"
        echo "./gradlew $OHOS_KMP_RUN_GRADLE_TASK -PharmonyAppPath=..."
        ./gradlew "$OHOS_KMP_RUN_GRADLE_TASK" "${GRADLE_OHOS_ARGS[@]}"
    else
        echo "./gradlew $OHOS_KMP_RUN_GRADLE_TASK"
        ./gradlew "$OHOS_KMP_RUN_GRADLE_TASK"
    fi
elif [ "$PLATFORM" = "iosSimulatorArm64" ]; then
    ./gradlew ":${OHOS_KMP_RUN_GRADLE_MODULE}:linkDebugFrameworkIosSimulatorArm64"
else
    echo -e "\033[31mError: Unsupported platform '$PLATFORM'\033[0m"
    exit 4
fi
echo "[Harmony-Debug-Pipeline] Build: KMP publish finished — next hvigor HAP (incremental builds may be faster)"
echo "  - OHOS entry module: $OHOS_KMP_RUN_ENTRY_MODULE"
# SO packaging end time
HAP_START_TIME_MS=$(ohos_kmp_now_ms)
# --- Subsequent install logic (hdc install etc.) ---
# ====================== [4. HAP Package Build] ======================
# Switch to harmonyApp directory for subsequent OHOS commands
if [ ! -d "$HARMONY_APP_DIR" ]; then
    echo -e "\033[31mError: harmonyApp directory not found: $HARMONY_APP_DIR\033[0m"
    exit 4
fi
cd "$HARMONY_APP_DIR"
echo "Switched to harmonyApp directory: $(pwd)"
echo "Running Hvigor HAP packaging (buildMode=$BUILD_MODE)..."
# ohpm install / hvigor --sync are not run here: HarmonyOS Sync handles them (project open, Sync button).
if [ "$BUILD_MODE" = "release" ]; then
    node "$DEVECO_HOME/tools/hvigor/bin/hvigorw.js" --mode module -p module="$OHOS_KMP_RUN_ENTRY_MODULE" -p product=default -p buildMode=release -p requiredDeviceType=phone assembleHap compileNative --analyze=normal --parallel --incremental --daemon
else
    node "$DEVECO_HOME/tools/hvigor/bin/hvigorw.js" --mode module -p module="${OHOS_KMP_RUN_ENTRY_MODULE}@default" -p product=default -p buildMode=debug -p requiredDeviceType=phone assembleHap --analyze=normal --parallel --incremental --daemon
fi
echo "[Harmony-Debug-Pipeline] Build: HAP assemble finished"

# ====================== [5. Install and Push Debug Components] ======================
AVAILABLE_TARGETS=$("$HDC_BIN" list targets)
HAP_DIR="./${OHOS_KMP_RUN_ENTRY_MODULE}/build/default/outputs/default"
SIGNED_HAP="${OHOS_KMP_RUN_ENTRY_MODULE}-default-signed.hap"
HAP_FILE="$HAP_DIR/$SIGNED_HAP"
echo "Package path: $HAP_DIR/$SIGNED_HAP"

# Check if signed HAP package exists
if [ ! -f "$HAP_FILE" ]; then
    echo -e "\033[31mError: Signed HAP package not found!\033[0m"
    echo ""
    echo -e "\033[33mExpected path:\033[0m"
    echo "  $HARMONY_APP_DIR/${OHOS_KMP_RUN_ENTRY_MODULE}/build/default/outputs/default/${OHOS_KMP_RUN_ENTRY_MODULE}-default-signed.hap"
    echo ""
    echo -e "\033[33mPossible causes:\033[0m"
    echo "  • HAP package has not been built yet"
    echo "  • Build process failed"
    echo "  • HAP package is not signed"
    echo ""
    echo -e "\033[36mSuggested actions:\033[0m"
    echo "  1. Check the build logs above for errors"
    echo "  2. Verify DevEco Studio signing configuration is correct"
    echo "  3. Manually build and sign HAP package in DevEco Studio"
    echo "  4. Check files in ${OHOS_KMP_RUN_ENTRY_MODULE}/build/default/outputs/default/ directory"
    exit 6
fi
AVAILABLE_TARGETS=$("$HDC_BIN" list targets)
if ! echo "$AVAILABLE_TARGETS" | grep -q "$TARGET_ID"; then
    echo -e "\033[31mError: Device $TARGET_ID is offline!\033[0m"
    exit 5
fi

echo "[Harmony-Debug-Pipeline] Install: bm install signed HAP (may uninstall/reinstall if a prior install failed)"
echo "Pushing debug components and installing HAP..."
echo "  - Device: $TARGET_ID"
# Install HAP (using temp directory)
REMOTE_HAP_DIR="/data/local/tmp/debug_install"
"$HDC_BIN" -t "$TARGET_ID" shell mkdir -p "$REMOTE_HAP_DIR"
"$HDC_BIN" -t "$TARGET_ID" file send "$HAP_FILE" "$REMOTE_HAP_DIR"

INSTALL_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell bm install -p "$REMOTE_HAP_DIR/$SIGNED_HAP" 2>&1)
INSTALL_RESULT=$?
echo "Install status: $INSTALL_OUTPUT"
if echo "$INSTALL_OUTPUT" | grep -qE "failed"; then
    echo "Install failed detected, uninstalling and reinstalling..."
    "$HDC_BIN" -t "$TARGET_ID" shell bm uninstall -n "$BUNDLE_NAME" >/dev/null 2>&1 || true
    sleep 5
    INSTALL_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell bm install -p "$REMOTE_HAP_DIR/$SIGNED_HAP" 2>&1)
    sleep 5
fi
if ! echo "$INSTALL_OUTPUT" | grep -qiE "fail|error"; then
    echo "[Harmony-Deploy-Snapshot] install-ok"
else
    echo "[Harmony-Debug-Pipeline] Install failed - deploy snapshot not recorded."
fi
# ====================== [6. App Launch and Debug Mount] ======================
echo "[Harmony-Debug-Pipeline] Run: aa start -a $ABILITY_NAME -b $BUNDLE_NAME -m $OHOS_KMP_RUN_ENTRY_MODULE (DEBUG_MODE=$DEBUG_MODE; debug uses -D)"
echo -e "\033[33mLaunching app and starting debug listener...\033[0m"
"$HDC_BIN" -t "$TARGET_ID" shell rm -rf "$REMOTE_HAP_DIR"
# Get system version
#SYSTEM_VERSION=$($HDC_BIN -t $TARGET_ID shell param get const.ohos.apiversion 2>/dev/null || echo "unknown")
#echo "Detected system version: $SYSTEM_VERSION"

# Check screen lock status and prompt
echo ""
echo -e "\033[33m  Important:\033[0m"
echo -e "  If device screen is locked, please unlock it manually"
echo -e "  System cannot auto-unlock in developer mode (security restriction)"
echo ""

# Step 1: Start app (with -D if debug mode enabled)
LAUNCH_START_TIME_MS=$(ohos_kmp_now_ms)
echo "  -> Executing aa start (launch app)..."
if [ "$DEBUG_MODE" = "debug" ]; then
    echo "  -> Debug mode, starting with -D flag"
    AA_START_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell aa start -a "$ABILITY_NAME" -b "$BUNDLE_NAME" -m "$OHOS_KMP_RUN_ENTRY_MODULE" -D 2>&1)
else
    echo "  -> Attach mode, starting without -D flag"
    AA_START_OUTPUT=$("$HDC_BIN" -t "$TARGET_ID" shell aa start -a "$ABILITY_NAME" -b "$BUNDLE_NAME" -m "$OHOS_KMP_RUN_ENTRY_MODULE" 2>&1)
fi
LAUNCH_END_TIME_MS=$(ohos_kmp_now_ms)

AA_START_RESULT=$?
# Check if screen lock error
if echo "$AA_START_OUTPUT" | grep -q "10106102\|screen is locked"; then
    echo -e "\033[31mError: Device screen is locked!\033[0m"
    echo ""
    echo -e "\033[33mPlease follow these steps:\033[0m"
    echo "  1. Manually unlock device screen"
    echo "  2. Keep screen awake (recommended for dev: Settings -> Display & Brightness -> Screen timeout -> Never)"
    echo "  3. Run this script again"
    echo ""
    echo -e "\033[36mNote: Auto-unlock is not available in developer mode (system security restriction)\033[0m"
    exit 1
fi
# If start failed but not screen lock error, continue anyway
if [ $AA_START_RESULT -ne 0 ]; then
    echo -e "\033[33m  App start command returned non-zero exit code, but continuing...\033[0m"
fi
echo "------------------------------------------------------------"
echo -e "\033[32mBuild, install and app launch completed!\033[0m"

echo -e "App info:"
echo -e "  - Bundle: $BUNDLE_NAME"
echo -e "  - Device: $TARGET_ID"
format_phase_duration_line "SO build time" "$START_TIME_MS" "$HAP_START_TIME_MS"
format_phase_duration_line "HAP package and push time" "$HAP_START_TIME_MS" "$LAUNCH_START_TIME_MS"
format_phase_duration_line "App launch time" "$LAUNCH_START_TIME_MS" "$LAUNCH_END_TIME_MS"
format_phase_duration_line "Total time" "$START_TIME_MS" "$LAUNCH_END_TIME_MS"
# ====================== 【6. Keep alive】 ======================
echo ""
echo -e "\033[32m▶ App running (click Stop button to end)...\033[0m"
echo ""