# CPU Monitor Setup Guide

This guide will walk you through setting up the CPU Monitor app on your Fire tablet step by step.

## Prerequisites

- Amazon Fire tablet (any generation)
- Email account with SMTP access
- Internet connection

## Step 1: Enable Developer Options

1. Go to **Settings** on your Fire tablet
2. Navigate to **Device Options** > **About Fire Tablet**
3. Find **Serial Number** and tap it **7 times**
4. You should see a message saying "You are now a developer!"

## Step 2: Enable Unknown Sources

1. Go to **Settings** > **Security & Privacy**
2. Find **Apps from Unknown Sources**
3. Enable the option for your preferred app installer (like "Downloader" or "ES File Explorer")

## Step 3: Install the App

### Option A: Using Downloader App (Recommended)
1. Open the **Downloader** app (available in Amazon Appstore)
2. Enter this URL: `https://your-server.com/cpu-monitor.apk`
3. Download and install the APK

### Option B: Using File Manager
1. Download the APK to your computer
2. Transfer it to your Fire tablet via USB or cloud storage
3. Use a file manager app to locate and install the APK

## Step 4: Configure Email Settings

### For Gmail Users
1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate an App Password**:
   - Go to Google Account settings
   - Security > 2-Step Verification > App passwords
   - Generate a password for "Mail"
   - Use this password in the app (not your regular Gmail password)

3. **App Settings**:
   - SMTP Host: `smtp.gmail.com`
   - SMTP Port: `587`
   - Username: Your Gmail address
   - Password: The App Password you generated
   - From Email: Your Gmail address
   - To Email: Where you want to receive reports

### For Other Email Providers

#### Outlook/Hotmail
- SMTP Host: `smtp-mail.outlook.com`
- SMTP Port: `587`
- Username: Your full email address
- Password: Your email password

#### Yahoo Mail
- SMTP Host: `smtp.mail.yahoo.com`
- SMTP Port: `587`
- Username: Your Yahoo email address
- Password: Your email password (or App Password if 2FA enabled)

## Step 5: Find App Package Names

### Method 1: Using ADB (Advanced)
1. Enable ADB in Developer Options
2. Connect to computer and run:
   ```bash
   adb shell pm list packages | grep -i "app_name"
   ```

### Method 2: Common Fire Tablet Apps
- **Kindle**: `com.amazon.kindle`
- **Netflix**: `com.netflix.mediaclient`
- **Prime Video**: `com.amazon.avod.thirdpartyclient`
- **YouTube**: `com.google.android.youtube`
- **Fire Browser**: `com.amazon.cloud9`
- **Spotify**: `com.spotify.music`
- **Facebook**: `com.facebook.katana`
- **Instagram**: `com.instagram.android`

### Method 3: Using Package Manager Apps
1. Install "Package Manager" or similar app from Amazon Appstore
2. Browse installed apps to find package names

## Step 6: Configure Monitoring

1. **Open the CPU Monitor app**
2. **Fill in Email Settings**:
   - Enter all required email information
   - Tap "Test Email Connection" to verify
3. **Set Monitoring Parameters**:
   - Enter the package name of the app you want to monitor
   - Choose report interval (recommended: 30 minutes)
4. **Save Settings**
5. **Enable Monitoring** by toggling the switch

## Step 7: Optimize for Fire Tablets

### Disable Battery Optimization
1. Go to **Settings** > **Battery**
2. Find **CPU Monitor** in the app list
3. Set to **"Don't optimize"** or **"Allow background activity"**

### Keep App in Recent Apps
1. After starting monitoring, don't swipe away the app
2. Keep it in your recent apps list
3. This helps ensure continuous monitoring

## Step 8: Test the Setup

1. **Start monitoring** with the toggle switch
2. **Wait for the first report** (based on your interval setting)
3. **Check your email** for the system report
4. **Verify the data** looks correct

## Troubleshooting Common Issues

### Email Not Working
- **Gmail**: Make sure you're using an App Password, not your regular password
- **Connection Failed**: Double-check SMTP host and port
- **Authentication Error**: Verify username and password
- **No Emails**: Check spam folder, verify "To" email address

### Monitoring Not Working
- **App Not Found**: Verify package name is correct
- **Service Stops**: Check battery optimization settings
- **No Data**: Make sure the monitored app is actually running

### Fire Tablet Specific Issues
- **Installation Fails**: Make sure "Unknown Sources" is enabled
- **App Crashes**: Grant all requested permissions
- **Background Issues**: Disable battery optimization

## Security Best Practices

1. **Use App Passwords**: Never use your main email password
2. **Regular Updates**: Keep the app updated
3. **Monitor Permissions**: Only grant necessary permissions
4. **Secure Network**: Use trusted Wi-Fi networks

## Getting Help

If you encounter issues:
1. Check this troubleshooting guide
2. Verify all settings are correct
3. Test email connection separately
4. Ensure the monitored app is running
5. Check device permissions and battery settings

## Sample Configuration

Here's a complete example configuration:

**Email Settings:**
- SMTP Host: `smtp.gmail.com`
- SMTP Port: `587`
- Username: `your.email@gmail.com`
- Password: `your-app-password`
- From Email: `your.email@gmail.com`
- To Email: `reports@yourdomain.com`

**Monitoring Settings:**
- Monitored App: `com.netflix.mediaclient`
- Report Interval: `30 minutes`
- Monitoring: `Enabled`

This setup will send you an email every 30 minutes with CPU/memory usage and Netflix app statistics.
