package com.cpumonitor.app;

import android.util.Log;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender {
    private static final String TAG = "EmailSender";
    
    private String smtpHost;
    private String smtpPort;
    private String username;
    private String password;
    private String fromEmail;
    private String toEmail;

    public EmailSender(String smtpHost, String smtpPort, String username, String password, 
                      String fromEmail, String toEmail) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.username = username;
        this.password = password;
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
    }

    public boolean sendSystemReport(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo) {
        return sendSystemReport(systemInfo, appInfo, false);
    }

    public boolean sendSystemReport(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo, boolean isStartup) {
        return sendSystemReport(systemInfo, appInfo, isStartup, 5);
    }

    public boolean sendSystemReport(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo, boolean isStartup, int intervalMinutes) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.ssl.trust", smtpHost);

            Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            
            String subjectPrefix = isStartup ? "CPU Monitor - STARTUP Report" : "CPU Monitor - Regular Report";
            message.setSubject(subjectPrefix + " - " + java.text.DateFormat.getDateTimeInstance().format(new java.util.Date()));

            String body = buildEmailBody(systemInfo, appInfo, isStartup, intervalMinutes);
            message.setText(body);

            Transport.send(message);
            Log.i(TAG, "Email sent successfully" + (isStartup ? " (startup)" : " (regular)"));
            return true;

        } catch (MessagingException e) {
            Log.e(TAG, "Failed to send email", e);
            return false;
        }
    }

    private String buildEmailBody(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo) {
        return buildEmailBody(systemInfo, appInfo, false);
    }

    private String buildEmailBody(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo, boolean isStartup) {
        return buildEmailBody(systemInfo, appInfo, isStartup, 5);
    }

    private String buildEmailBody(SystemMonitor.SystemInfo systemInfo, SystemMonitor.AppInfo appInfo, boolean isStartup, int intervalMinutes) {
        StringBuilder body = new StringBuilder();
        
        if (isStartup) {
            body.append("CPU Monitor - STARTUP Report\n");
            body.append("============================\n\n");
            body.append("Monitoring has been started successfully!\n");
            body.append("You will receive regular reports every ").append(intervalMinutes).append(" minutes.\n\n");
        } else {
            body.append("CPU Monitor - Regular Report\n");
            body.append("============================\n\n");
        }
        
        body.append("SYSTEM-WIDE RESOURCES:\n");
        body.append("=====================\n");
        body.append("Total CPU Usage: ").append(systemInfo.getFormattedCpuUsage()).append("\n");
        body.append("Total Memory Usage: ").append(systemInfo.getFormattedMemoryUsage()).append("\n");
        body.append("Total Memory Usage %: ").append(systemInfo.getFormattedMemoryPercent()).append("\n\n");
        
        body.append("MONITORED APPLICATION:\n");
        body.append("=====================\n");
        body.append("Package: ").append(appInfo.packageName).append("\n");
        body.append("Status: ").append(appInfo.isRunning ? "Running" : "Not Running").append("\n");
        if (appInfo.isRunning) {
            body.append("App CPU Usage: ").append(appInfo.getFormattedCpuUsage()).append("\n");
            body.append("App Memory Usage: ").append(appInfo.getFormattedMemoryUsage()).append("\n");
            
            // Enhanced CPU information
            if (appInfo.cpuSampleCount > 0) {
                body.append("CPU History: ").append(appInfo.getCpuUsageSummary()).append("\n");
            }
            
            // Calculate app's percentage of total system resources
            double appMemoryPercent = (double) appInfo.memoryUsage / systemInfo.totalMemory * 100;
            body.append("App Memory % of Total: ").append(String.format("%.2f%%", appMemoryPercent)).append("\n");
        } else {
            body.append("App CPU Usage: 0.0%\n");
            body.append("App Memory Usage: 0 B\n");
            body.append("App Memory % of Total: 0.00%\n");
        }
        body.append("\n");
        
        body.append("Report generated at: ").append(java.text.DateFormat.getDateTimeInstance().format(new java.util.Date())).append("\n");
        
        return body.toString();
    }

    public boolean testConnection() {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.ssl.trust", smtpHost);

            Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

            Transport transport = session.getTransport("smtp");
            transport.connect(smtpHost, Integer.parseInt(smtpPort), username, password);
            transport.close();
            
            Log.i(TAG, "Email connection test successful");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Email connection test failed", e);
            return false;
        }
    }

    public boolean sendTestEmail() {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.ssl.trust", smtpHost);

            Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("CPU Monitor - Test Email");

            String body = "This is a test email from CPU Monitor.\n\n" +
                         "If you receive this email, your email configuration is working correctly!\n\n" +
                         "Test sent at: " + java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
            message.setText(body);

            Transport.send(message);
            Log.i(TAG, "Test email sent successfully");
            return true;

        } catch (MessagingException e) {
            Log.e(TAG, "Failed to send test email", e);
            return false;
        }
    }
}
