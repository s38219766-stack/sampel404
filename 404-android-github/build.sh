#!/usr/bin/env sh

# 404 SP DAW - Simple Android Build Script
# This script builds the APK automatically

echo "======================================"
echo "  404 SP DAW - Android Build Script"
echo "======================================"
echo ""

# Check if Android SDK is available
if [ -z "$ANDROID_HOME" ]; then
    echo "WARNING: ANDROID_HOME not set"
    echo "Please set ANDROID_HOME to your Android SDK path"
    echo "Example: export ANDROID_HOME=\$HOME/Android/Sdk"
    echo ""
fi

# Build the APK
echo "Building APK..."
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "======================================"
    echo "  BUILD SUCCESS!"
    echo "======================================"
    echo ""
    echo "Your APK is ready:"
    echo "  app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "To install on device:"
    echo "  adb install app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "Or copy the file to your phone and install manually."
else
    echo ""
    echo "======================================"
    echo "  BUILD FAILED"
    echo "======================================"
    echo ""
    echo "Check the errors above."
    echo "Make sure you have:"
    echo "  - Android Studio installed"
    echo "  - Android SDK 34+"
    echo "  - NDK 25+"
fi
