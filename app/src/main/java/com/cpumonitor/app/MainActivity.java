package com.cpumonitor.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    
    private EditText smtpHostEdit;
    private EditText smtpPortEdit;
    private EditText emailUsernameEdit;
    private EditText emailPasswordEdit;
    private EditText fromEmailEdit;
    private EditText toEmailEdit;
    private EditText monitoredAppEdit;
    private Spinner intervalSpinner;
    private Switch monitoringSwitch;
    private Button testEmailButton;
    private Button saveSettingsButton;
    private TextView statusText;
    private TextView buildVersionText;
    
    private SharedPreferences preferences;
    private SystemMonitor systemMonitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        preferences = getSharedPreferences("CPU_Monitor_Prefs", Context.MODE_PRIVATE);
        systemMonitor = new SystemMonitor(this);
        
        initializeViews();
        loadSettings();
        updateStatus();
        setBuildVersion();
    }

    private void initializeViews() {
        smtpHostEdit = findViewById(R.id.smtp_host);
        smtpPortEdit = findViewById(R.id.smtp_port);
        emailUsernameEdit = findViewById(R.id.email_username);
        emailPasswordEdit = findViewById(R.id.email_password);
        fromEmailEdit = findViewById(R.id.from_email);
        toEmailEdit = findViewById(R.id.to_email);
        monitoredAppEdit = findViewById(R.id.monitored_app);
        intervalSpinner = findViewById(R.id.interval_spinner);
        monitoringSwitch = findViewById(R.id.monitoring_switch);
        testEmailButton = findViewById(R.id.test_email_button);
        saveSettingsButton = findViewById(R.id.save_settings_button);
        statusText = findViewById(R.id.status_text);
        buildVersionText = findViewById(R.id.build_version_text);
        
        // Set up interval spinner
        String[] intervals = {"1", "5", "10", "15", "30", "60", "120"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, intervals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        intervalSpinner.setAdapter(adapter);
        
        // Set up listeners
        monitoringSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                startMonitoring();
            } else {
                stopMonitoring();
            }
        });
        
        testEmailButton.setOnClickListener(v -> testEmailConnection());
        saveSettingsButton.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        smtpHostEdit.setText(preferences.getString("smtp_host", "smtp.gmail.com"));
        smtpPortEdit.setText(preferences.getString("smtp_port", "587"));
        emailUsernameEdit.setText(preferences.getString("email_username", ""));
        emailPasswordEdit.setText(preferences.getString("email_password", ""));
        fromEmailEdit.setText(preferences.getString("from_email", ""));
        toEmailEdit.setText(preferences.getString("to_email", ""));
        monitoredAppEdit.setText(preferences.getString("monitored_app", ""));
        
        String interval = preferences.getString("interval_minutes", "30");
        String[] intervals = {"5", "10", "15", "30", "60", "120"};
        for (int i = 0; i < intervals.length; i++) {
            if (intervals[i].equals(interval)) {
                intervalSpinner.setSelection(i);
                break;
            }
        }
        
        monitoringSwitch.setChecked(isServiceRunning());
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("smtp_host", smtpHostEdit.getText().toString().trim());
        editor.putString("smtp_port", smtpPortEdit.getText().toString().trim());
        editor.putString("email_username", emailUsernameEdit.getText().toString().trim());
        editor.putString("email_password", emailPasswordEdit.getText().toString().trim());
        editor.putString("from_email", fromEmailEdit.getText().toString().trim());
        editor.putString("to_email", toEmailEdit.getText().toString().trim());
        editor.putString("monitored_app", monitoredAppEdit.getText().toString().trim());
        editor.putString("interval_minutes", intervalSpinner.getSelectedItem().toString());
        editor.apply();
        
        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    private void testEmailConnection() {
        String smtpHost = smtpHostEdit.getText().toString().trim();
        String smtpPort = smtpPortEdit.getText().toString().trim();
        String username = emailUsernameEdit.getText().toString().trim();
        String password = emailPasswordEdit.getText().toString().trim();
        String fromEmail = fromEmailEdit.getText().toString().trim();
        String toEmail = toEmailEdit.getText().toString().trim();
        
        if (smtpHost.isEmpty() || username.isEmpty() || password.isEmpty() || 
            fromEmail.isEmpty() || toEmail.isEmpty()) {
            Toast.makeText(this, "Please fill in all email settings", Toast.LENGTH_SHORT).show();
            return;
        }
        
        testEmailButton.setEnabled(false);
        testEmailButton.setText("Testing...");
        
        new Thread(() -> {
            EmailSender emailSender = new EmailSender(smtpHost, smtpPort, username, password, fromEmail, toEmail);
            boolean success = emailSender.sendTestEmail();
            
            runOnUiThread(() -> {
                testEmailButton.setEnabled(true);
                testEmailButton.setText("Test Email");
                
                if (success) {
                    Toast.makeText(this, "Test email sent successfully! Check your inbox.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Failed to send test email. Check your settings.", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void startMonitoring() {
        android.util.Log.d(TAG, "startMonitoring() called");
        
        if (!validateSettings()) {
            android.util.Log.e(TAG, "Settings validation failed");
            Toast.makeText(this, "Please configure all settings first", Toast.LENGTH_SHORT).show();
            monitoringSwitch.setChecked(false);
            return;
        }
        
        android.util.Log.d(TAG, "Settings validated, starting service");
        
        Intent serviceIntent = new Intent(this, MonitorService.class);
        serviceIntent.putExtra("action", "start");
        startForegroundService(serviceIntent);
        
        android.util.Log.d(TAG, "Service start command sent");
        Toast.makeText(this, "Monitoring started", Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    private void stopMonitoring() {
        Intent serviceIntent = new Intent(this, MonitorService.class);
        serviceIntent.putExtra("action", "stop");
        startService(serviceIntent);
        
        Toast.makeText(this, "Monitoring stopped", Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    private boolean validateSettings() {
        boolean smtpHostValid = !smtpHostEdit.getText().toString().trim().isEmpty();
        boolean usernameValid = !emailUsernameEdit.getText().toString().trim().isEmpty();
        boolean passwordValid = !emailPasswordEdit.getText().toString().trim().isEmpty();
        boolean fromEmailValid = !fromEmailEdit.getText().toString().trim().isEmpty();
        boolean toEmailValid = !toEmailEdit.getText().toString().trim().isEmpty();
        boolean monitoredAppValid = !monitoredAppEdit.getText().toString().trim().isEmpty();
        
        android.util.Log.d(TAG, "Settings validation: smtpHost=" + smtpHostValid + 
                             ", username=" + usernameValid + ", password=" + passwordValid + 
                             ", fromEmail=" + fromEmailValid + ", toEmail=" + toEmailValid + 
                             ", monitoredApp=" + monitoredAppValid);
        
        return smtpHostValid && usernameValid && passwordValid && fromEmailValid && toEmailValid && monitoredAppValid;
    }

    private boolean isServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (MonitorService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    private void updateStatus() {
        if (isServiceRunning()) {
            statusText.setText("Status: Monitoring Active");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            statusText.setText("Status: Monitoring Inactive");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    private void setBuildVersion() {
        try {
            // Get version info
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            int versionCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
            
            // Use current time as build time (since we can't get actual build time easily)
            String currentTime = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm:ss", 
                new java.util.Date()).toString();
            
            String buildInfo = String.format("Build: v%s (%d) - %s", versionName, versionCode, currentTime);
            buildVersionText.setText(buildInfo);
            
            android.util.Log.d(TAG, "Build version set: " + buildInfo);
        } catch (Exception e) {
            buildVersionText.setText("Build: Unknown");
            android.util.Log.e(TAG, "Failed to set build version", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }
}
