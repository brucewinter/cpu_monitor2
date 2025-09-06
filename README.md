# CPU Monitor Android App

A powerful Android application for monitoring system resources and specific applications with email reporting capabilities.

## 🚀 Features

- **System-wide monitoring**: CPU usage, memory usage, and system statistics
- **App-specific monitoring**: Track individual applications (like Home Assistant)
- **Email reporting**: Automated email reports at configurable intervals (1-120 minutes)
- **Real-time monitoring**: Background service with foreground notifications
- **CPU history tracking**: Average and peak CPU usage over time
- **Smart app detection**: Finds apps by partial name or full package name
- **Modern Android support**: Works on Android 11+ with proper permissions

## 📱 Screenshots

The app provides a clean interface for:
- Configuring SMTP email settings
- Setting monitoring intervals (1 minute for debugging, up to 2 hours)
- Specifying which app to monitor
- Viewing build version and compilation time
- Testing email connectivity

## 🛠️ Technical Details

### Architecture
- **MainActivity**: UI and settings management
- **MonitorService**: Background monitoring service
- **SystemMonitor**: System resource collection
- **EmailSender**: SMTP email functionality

### Key Technologies
- **Java**: Core application logic
- **Android Services**: Background monitoring
- **JavaMail**: Email functionality
- **ActivityManager**: System resource monitoring
- **SharedPreferences**: Settings persistence

### Permissions Required
- `INTERNET`: Email sending
- `ACCESS_NETWORK_STATE`: Network connectivity checks
- `WAKE_LOCK`: Keep monitoring active
- `FOREGROUND_SERVICE`: Background monitoring
- `FOREGROUND_SERVICE_DATA_SYNC`: Data synchronization
- `POST_NOTIFICATIONS`: Status notifications
- `QUERY_ALL_PACKAGES`: App detection (Android 11+)

## 📋 Setup Instructions

### Prerequisites
- Android Studio
- Android SDK (API level 21+)
- Java 8 or higher

### Building the App

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/cpu-monitor-android.git
   cd cpu-monitor-android
   ```

2. **Open in Android Studio**:
   - Launch Android Studio
   - Open the project folder
   - Wait for Gradle sync to complete

3. **Build the app**:
   - Click "Build" → "Make Project"
   - Or use the build scripts: `./gradlew assembleDebug`

### Installation

1. **Enable Developer Options** on your Android device
2. **Enable USB Debugging**
3. **Connect device** via USB
4. **Install the app**: `./gradlew installDebug`

## ⚙️ Configuration

### Email Settings
- **SMTP Host**: e.g., `smtp.gmail.com`
- **Port**: Usually `587` for TLS
- **Username**: Your email address
- **Password**: App password (for Gmail, enable 2FA and use app password)
- **From/To Email**: Email addresses for reports

### Monitoring Settings
- **Interval**: 1-120 minutes (1 minute recommended for debugging)
- **Monitored App**: Enter app name (e.g., `homeassistant`) or full package name

### Example Configuration
```
SMTP Host: smtp.gmail.com
Port: 587
Username: your.email@gmail.com
Password: your-app-password
From Email: your.email@gmail.com
To Email: reports@yourdomain.com
Interval: 5 minutes
Monitored App: homeassistant
```

## 📊 Email Reports

The app sends detailed email reports including:

```
CPU Monitor - Regular Report
============================

SYSTEM-WIDE RESOURCES:
=====================
Total CPU Usage: 15.2%
Total Memory Usage: 8.5 GB / 15.2 GB
Total Memory Usage %: 55.9%

MONITORED APPLICATION:
=====================
Package: io.homeassistant.companion.android
Status: Running
App CPU Usage: 2.3%
App Memory Usage: 45.2 MB
CPU History: Current: 2.3% | Avg: 1.8% | Peak: 5.2% (12 samples)
App Memory % of Total: 0.15%

Report generated at: Sep 6, 2025 11:41:37 AM
```

## 🔧 Troubleshooting

### Common Issues

1. **"Status: Not Running"** for known apps:
   - Ensure the app is actually installed and running
   - Try using the full package name instead of partial name
   - Check that `QUERY_ALL_PACKAGES` permission is granted

2. **CPU always shows 0% or 25%**:
   - This is normal on some Android versions due to security restrictions
   - The app uses fallback methods for CPU detection
   - Memory monitoring should still work correctly

3. **Email not sending**:
   - Verify SMTP settings
   - For Gmail: Enable 2FA and use app password
   - Check internet connectivity
   - Use "Test Email" button to verify settings

4. **App not found in monitoring**:
   - Use partial app names (e.g., `chrome` instead of full package name)
   - Check the logs for detailed app detection information
   - Ensure the app is installed and has been run at least once

### Debug Mode
- Use **1-minute intervals** for rapid testing
- Check Android Studio Logcat for detailed logs
- Look for "SystemMonitor" and "MonitorService" tags

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit changes: `git commit -am 'Add feature'`
4. Push to branch: `git push origin feature-name`
5. Submit a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Built with Android Studio and Java
- Uses JavaMail for email functionality
- Inspired by the need for reliable system monitoring on Android devices

## 📞 Support

If you encounter issues or have questions:
1. Check the troubleshooting section above
2. Review the Android Studio Logcat output
3. Open an issue on GitHub with detailed information
4. Include device model, Android version, and error logs

---

**Note**: This app requires appropriate permissions and may not work on all Android devices due to manufacturer-specific restrictions on system monitoring.