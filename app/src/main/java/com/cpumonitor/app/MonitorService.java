package com.cpumonitor.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MonitorService extends Service {
    private static final String TAG = "MonitorService";
    private static final String CHANNEL_ID = "MonitorServiceChannel";
    private static final int NOTIFICATION_ID = 1;
    
    private ScheduledExecutorService scheduler;
    private SystemMonitor systemMonitor;
    private EmailSender emailSender;
    private SharedPreferences preferences;
    
    private String monitoredAppPackage;
    private int intervalMinutes;
    private boolean isMonitoring = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        systemMonitor = new SystemMonitor(this);
        preferences = getSharedPreferences("CPU_Monitor_Prefs", Context.MODE_PRIVATE);
        loadSettings();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getStringExtra("action");
            if ("start".equals(action)) {
                startMonitoring();
            } else if ("stop".equals(action)) {
                stopMonitoring();
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        stopMonitoring();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_ID,
                "CPU Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    private void startForegroundService() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, 
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CPU Monitor")
            .setContentText("Monitoring system resources...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .build();

        startForeground(NOTIFICATION_ID, notification);
    }

    private void startMonitoring() {
        if (isMonitoring) {
            return;
        }

        loadSettings();
        
        if (!validateSettings()) {
            Log.e(TAG, "Invalid settings, cannot start monitoring");
            return;
        }

        isMonitoring = true;
        startForegroundService();
        
        // Send immediate startup email
        performMonitoring(true);
        
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::performMonitoring, intervalMinutes, intervalMinutes, TimeUnit.MINUTES);
        
        Log.i(TAG, "Monitoring started with " + intervalMinutes + " minute intervals - startup email sent");
    }

    private void stopMonitoring() {
        if (!isMonitoring) {
            return;
        }

        isMonitoring = false;
        
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
        
        stopForeground(true);
        stopSelf();
        
        Log.i(TAG, "Monitoring stopped");
    }

    private void performMonitoring() {
        performMonitoring(false);
    }

    private void performMonitoring(boolean isStartup) {
        try {
            Log.d(TAG, "Performing monitoring check..." + (isStartup ? " (startup)" : ""));
            
            // Get system information
            SystemMonitor.SystemInfo systemInfo = systemMonitor.getSystemInfo();
            
            // Get app information
            SystemMonitor.AppInfo appInfo = systemMonitor.getAppInfo(monitoredAppPackage);
            
            // Send email report in background thread to avoid NetworkOnMainThreadException
            if (emailSender != null) {
                new Thread(() -> {
                    try {
                        boolean success = emailSender.sendSystemReport(systemInfo, appInfo, isStartup, intervalMinutes);
                        Log.d(TAG, "Email sent: " + success + (isStartup ? " (startup)" : ""));
                    } catch (Exception e) {
                        Log.e(TAG, "Error sending email", e);
                    }
                }).start();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during monitoring", e);
        }
    }

    private void loadSettings() {
        String smtpHost = preferences.getString("smtp_host", "");
        String smtpPort = preferences.getString("smtp_port", "587");
        String username = preferences.getString("email_username", "");
        String password = preferences.getString("email_password", "");
        String fromEmail = preferences.getString("from_email", "");
        String toEmail = preferences.getString("to_email", "");
        
        monitoredAppPackage = preferences.getString("monitored_app", "");
        String intervalStr = preferences.getString("interval_minutes", "30");
        try {
            intervalMinutes = Integer.parseInt(intervalStr);
        } catch (NumberFormatException e) {
            intervalMinutes = 30; // Default fallback
        }
        
        if (!smtpHost.isEmpty() && !username.isEmpty() && !password.isEmpty() && 
            !fromEmail.isEmpty() && !toEmail.isEmpty()) {
            emailSender = new EmailSender(smtpHost, smtpPort, username, password, fromEmail, toEmail);
        }
    }

    private boolean validateSettings() {
        return emailSender != null && 
               !monitoredAppPackage.isEmpty() && 
               intervalMinutes > 0;
    }
}
