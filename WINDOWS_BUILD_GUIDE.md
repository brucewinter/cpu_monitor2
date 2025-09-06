# Windows 11 Build Guide - CPU Monitor Android App

This guide will walk you through compiling the CPU Monitor Android app on Windows 11 using the command line.

## Prerequisites

### 1. Java Development Kit (JDK)
- **Required**: JDK 8 or higher
- **Recommended**: JDK 11 or JDK 17

**Installation Steps:**
1. Go to [Eclipse Temurin](https://adoptium.net/)
2. Download "Eclipse Temurin JDK" for Windows x64
3. Run the installer with default settings
4. Verify installation by opening Command Prompt and running:
   ```cmd
   java -version
   ```

### 2. Android SDK
You have two options:

#### Option A: Android Studio (Recommended)
1. Download [Android Studio](https://developer.android.com/studio)
2. Install with default settings
3. Open Android Studio and complete the setup wizard
4. The SDK will be installed automatically to:
   `C:\Users\%USERNAME%\AppData\Local\Android\Sdk`

#### Option B: Command Line Tools Only
1. Download [Android SDK Command Line Tools](https://developer.android.com/studio#command-tools)
2. Extract to `C:\Android\Sdk`
3. Set environment variable: `ANDROID_HOME=C:\Android\Sdk`

### 3. Required SDK Components
After installing the Android SDK, install these components:

```cmd
# Using Android Studio SDK Manager (GUI)
# Or using command line:
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

## Environment Setup

### 1. Set Environment Variables
Add these to your system environment variables:

**ANDROID_HOME** (or ANDROID_SDK_ROOT):
- Default location: `C:\Users\%USERNAME%\AppData\Local\Android\Sdk`
- Or: `C:\Android\Sdk` (if using command line tools)

**PATH** (add these paths):
- `%ANDROID_HOME%\tools`
- `%ANDROID_HOME%\platform-tools`
- `%ANDROID_HOME%\build-tools\34.0.0`

### 2. Verify Setup
Open a new Command Prompt and run:
```cmd
java -version
echo %ANDROID_HOME%
adb version
```

## Quick Build Process

### Method 1: Using Provided Scripts (Easiest)

1. **Open Command Prompt as Administrator**
2. **Navigate to the project directory**:
   ```cmd
   cd C:\path\to\cpu_monitor1
   ```

3. **Run the setup script**:
   ```cmd
   setup-windows.bat
   ```

4. **Build the app**:
   ```cmd
   build.bat
   ```

### Method 2: Manual Build Process

1. **Open Command Prompt**
2. **Navigate to project directory**:
   ```cmd
   cd C:\path\to\cpu_monitor1
   ```

3. **Clean previous builds**:
   ```cmd
   gradlew.bat clean
   ```

4. **Build debug APK**:
   ```cmd
   gradlew.bat assembleDebug
   ```

5. **Build release APK**:
   ```cmd
   gradlew.bat assembleRelease
   ```

## Build Outputs

After successful compilation, you'll find:

- **Debug APK**: `app\build\outputs\apk\debug\app-debug.apk`
- **Release APK**: `app\build\outputs\apk\release\app-release-unsigned.apk`

## Installing on Fire Tablet

### 1. Transfer APK to Fire Tablet
- Use USB cable and copy to Downloads folder
- Or use cloud storage (Google Drive, Dropbox)
- Or email the APK to yourself

### 2. Enable Unknown Sources
1. Go to **Settings** > **Security & Privacy**
2. Enable **"Apps from Unknown Sources"**

### 3. Install APK
1. Use a file manager app to locate the APK
2. Tap the APK file to install
3. Grant necessary permissions

## Troubleshooting

### Common Issues

#### "Java not found"
```cmd
# Solution: Install JDK and add to PATH
# Download from: https://adoptium.net/
```

#### "ANDROID_HOME not set"
```cmd
# Solution: Set environment variable
set ANDROID_HOME=C:\Users\%USERNAME%\AppData\Local\Android\Sdk
```

#### "Gradle build failed"
```cmd
# Solution: Check Android SDK components
sdkmanager --list
sdkmanager "platforms;android-34" "build-tools;34.0.0"
```

#### "Permission denied" errors
- Run Command Prompt as Administrator
- Check file permissions in project directory

#### "Out of memory" errors
```cmd
# Solution: Increase Gradle memory
set GRADLE_OPTS=-Xmx2048m
```

### Windows 11 Specific Issues

#### Windows Defender blocking build
1. Add project folder to Windows Defender exclusions
2. Or temporarily disable real-time protection during build

#### PowerShell execution policy
```powershell
# If using PowerShell, set execution policy
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

#### Long path issues
```cmd
# Enable long path support in Windows 11
# Go to: Settings > System > About > Advanced system settings
# > Environment Variables > System Variables
# Add: _NT_SYMBOLIC_LINK_FLAGS = 1
```

## Advanced Build Options

### Build with specific configuration
```cmd
# Debug build only
gradlew.bat assembleDebug

# Release build only
gradlew.bat assembleRelease

# Clean and build
gradlew.bat clean assembleDebug

# Build with verbose output
gradlew.bat assembleDebug --info
```

### Sign APK for distribution
```cmd
# Generate keystore (first time only)
keytool -genkey -v -keystore cpu-monitor-key.keystore -alias cpu-monitor -keyalg RSA -keysize 2048 -validity 10000

# Sign the APK
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore cpu-monitor-key.keystore app-release-unsigned.apk cpu-monitor
```

## Performance Tips

### Faster builds
```cmd
# Enable Gradle daemon
gradlew.bat --daemon

# Use parallel builds
gradlew.bat assembleDebug --parallel

# Use build cache
gradlew.bat assembleDebug --build-cache
```

### Reduce build time
- Keep Android Studio closed during command line builds
- Use SSD storage for better I/O performance
- Close unnecessary applications

## Verification

After building, verify the APK:

```cmd
# Check APK info
aapt dump badging app-debug.apk

# Install and test
adb install app-debug.apk
```

## Next Steps

1. **Test the APK** on your Fire tablet
2. **Configure the app** with your email settings
3. **Set up monitoring** for your desired app
4. **Verify email reports** are working

## Support

If you encounter issues:
1. Check this troubleshooting guide
2. Verify all prerequisites are installed
3. Ensure environment variables are set correctly
4. Try building with verbose output: `gradlew.bat assembleDebug --info`

## Build Scripts Reference

- `setup-windows.bat` - Checks system requirements and setup
- `build.bat` - Complete build process with error checking
- `gradlew.bat` - Gradle wrapper for Windows
- `gradlew` - Gradle wrapper for Unix systems

The build process should take 2-5 minutes on a modern Windows 11 system with SSD storage.
