#!/bin/bash

#############################################
# Android Build Environment Setup for Linux/WSL
# IR TV Remote App
#############################################

set -e

echo "========================================"
echo "  Android Build Environment Setup"
echo "  For Linux / WSL"
echo "========================================"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print status
print_status() {
    echo -e "${GREEN}[✓]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[!]${NC} $1"
}

print_error() {
    echo -e "${RED}[✗]${NC} $1"
}

# Check if running as root
if [ "$EUID" -eq 0 ]; then
    print_error "Please do not run this script as root/sudo"
    exit 1
fi

# Step 1: Install Java JDK 17
echo ""
echo "Step 1: Installing Java JDK 17..."
echo "-----------------------------------"

if java -version 2>&1 | grep -q "17"; then
    print_status "Java 17 is already installed"
else
    print_warning "Installing Java JDK 17 (requires sudo password)..."
    sudo apt update
    sudo apt install -y openjdk-17-jdk unzip wget
    print_status "Java JDK 17 installed"
fi

# Verify Java
java -version
echo ""

# Step 2: Set up Android SDK directory
echo "Step 2: Setting up Android SDK..."
echo "-----------------------------------"

ANDROID_SDK_DIR="$HOME/android-sdk"
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"

if [ -d "$ANDROID_SDK_DIR/cmdline-tools/latest" ]; then
    print_status "Android SDK directory already exists"
else
    mkdir -p "$ANDROID_SDK_DIR/cmdline-tools"
    cd "$ANDROID_SDK_DIR/cmdline-tools"

    print_warning "Downloading Android command line tools..."
    wget -q --show-progress "$CMDLINE_TOOLS_URL" -O cmdline-tools.zip

    print_warning "Extracting..."
    unzip -q cmdline-tools.zip
    mv cmdline-tools latest
    rm cmdline-tools.zip

    print_status "Android SDK command line tools installed"
fi

# Step 3: Set environment variables
echo ""
echo "Step 3: Configuring environment variables..."
echo "---------------------------------------------"

BASHRC="$HOME/.bashrc"

# Check if variables already set
if grep -q "ANDROID_HOME" "$BASHRC"; then
    print_status "Environment variables already configured in .bashrc"
else
    echo '' >> "$BASHRC"
    echo '# Android SDK Environment Variables' >> "$BASHRC"
    echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64' >> "$BASHRC"
    echo 'export ANDROID_HOME=$HOME/android-sdk' >> "$BASHRC"
    echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin' >> "$BASHRC"
    echo 'export PATH=$PATH:$ANDROID_HOME/platform-tools' >> "$BASHRC"
    echo 'export PATH=$PATH:$ANDROID_HOME/build-tools/34.0.0' >> "$BASHRC"
    print_status "Environment variables added to .bashrc"
fi

# Export for current session
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export ANDROID_HOME=$HOME/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/build-tools/34.0.0

# Step 4: Install SDK components
echo ""
echo "Step 4: Installing Android SDK components..."
echo "---------------------------------------------"

print_warning "This may take a few minutes..."

# Accept licenses first (yes to all)
yes | sdkmanager --sdk_root="$ANDROID_HOME" --licenses > /dev/null 2>&1 || true

# Install required components
sdkmanager --sdk_root="$ANDROID_HOME" "platforms;android-34" "build-tools;34.0.0" "platform-tools"

print_status "Android SDK components installed"

# Step 5: Create local.properties in project
echo ""
echo "Step 5: Configuring project..."
echo "--------------------------------"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
echo "sdk.dir=$ANDROID_HOME" > "$SCRIPT_DIR/local.properties"
print_status "local.properties created"

# Step 6: Build the APKs
echo ""
echo "Step 6: Building APKs..."
echo "------------------------"

cd "$SCRIPT_DIR"

# Make gradlew executable
chmod +x ./gradlew

print_warning "Building debug APK (this may take several minutes on first run)..."
./gradlew assembleDebug

print_warning "Building release APK..."
./gradlew assembleRelease

# Check if build succeeded
DEBUG_APK_PATH="$SCRIPT_DIR/app/build/outputs/apk/debug/app-debug.apk"
RELEASE_APK_PATH="$SCRIPT_DIR/app/build/outputs/apk/release/app-release-unsigned.apk"

echo ""
echo "========================================"
if [ -f "$DEBUG_APK_PATH" ]; then
    print_status "BUILD SUCCESSFUL!"
    echo ""
    echo "Debug APK (for testing):"
    echo -e "${GREEN}$DEBUG_APK_PATH${NC}"
    echo "Size: $(du -h "$DEBUG_APK_PATH" | cut -f1)"
    echo ""
    if [ -f "$RELEASE_APK_PATH" ]; then
        echo "Release APK (unsigned, smaller):"
        echo -e "${GREEN}$RELEASE_APK_PATH${NC}"
        echo "Size: $(du -h "$RELEASE_APK_PATH" | cut -f1)"
        echo ""
        print_warning "Note: Release APK is unsigned. Use debug APK for direct installation."
        echo "To sign release APK, see README.md for instructions."
    fi
    echo ""
    echo "To install on your phone:"
    echo "  1. Connect phone via USB with debugging enabled"
    echo "  2. Run: ./gradlew installDebug"
    echo "  OR"
    echo "  Copy the debug APK to your phone and install manually"
else
    print_error "BUILD FAILED"
    echo "Check the error messages above"
fi
echo "========================================"
