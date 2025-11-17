package com.college.portal.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class NotificationUtil {
    
    private static Properties mailProperties = new Properties();
    private static String fromEmail;
    private static String fromPassword;
    
    static {
        try {
            // Load mail configuration from properties file
            InputStream input = NotificationUtil.class.getResourceAsStream("/mail.properties");
            if (input != null) {
                mailProperties.load(input);
                fromEmail = mailProperties.getProperty("mail.from");
                fromPassword = mailProperties.getProperty("mail.from.password");
                input.close();
            } else {
                System.out.println("WARNING: mail.properties not found. Email notifications will be disabled.");
            }
        } catch (IOException e) {
            System.err.println("Error loading mail.properties: " + e.getMessage());
        }
    }
    
    /**
     * Send plain text email
     */
    public static boolean sendEmail(String toEmail, String subject, String body) {
        return sendEmail(toEmail, subject, body, false);
    }
    
    /**
     * Send email (plain text or HTML)
     */
    public static boolean sendEmail(String toEmail, String subject, String body, boolean isHtml) {
        try {
            if (fromEmail == null || fromPassword == null) {
                System.err.println("Mail configuration not loaded. Email not sent.");
                return false;
            }
            
            // Create session with authentication
            Session session = createMailSession();
            
            // Create message
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "College Event Portal"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject, "UTF-8");
            
            if (isHtml) {
                message.setContent(body, "text/html; charset=UTF-8");
            } else {
                message.setText(body, "UTF-8");
            }
            
            // Send message
            Transport.send(message);
            System.out.println("Email sent successfully to: " + toEmail);
            return true;
            
        } catch (Exception e) {
            System.err.println("Error sending email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Send HTML email (formatted)
     */
    public static boolean sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        return sendEmail(toEmail, subject, htmlBody, true);
    }
    
    /**
     * Send bulk emails to multiple recipients
     */
    public static void sendBulkEmails(java.util.List<String> recipients, String subject, String body, boolean isHtml) {
        for (String recipient : recipients) {
            sendEmail(recipient, subject, body, isHtml);
            try {
                // Add small delay to avoid rate limiting
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Send SMS notification (Stub for future integration)
     * Connect with: Twilio, AWS SNS, or any SMS provider
     */
    public static boolean sendSMS(String phoneNumber, String message) {
        /*
        TODO: Implement SMS integration with provider like Twilio
        
        Example with Twilio:
        
        TwilioClient.init(ACCOUNT_SID, AUTH_TOKEN);
        Message twilioMessage = Message.creator(
            new PhoneNumber("+1234567890"),     // From number
            new PhoneNumber(phoneNumber),        // To number
            message
        ).create();
        
        System.out.println("SMS sent with SID: " + twilioMessage.getSid());
        */
        
        System.out.println("SMS Stub: Would send to " + phoneNumber + ": " + message);
        return true;
    }
    
    /**
     * Send push notification (Stub for future integration)
     * Connect with: Firebase Cloud Messaging (FCM), Apple Push Notification (APN)
     */
    public static boolean sendPushNotification(String userId, String title, String message) {
        /*
        TODO: Implement push notification with FCM or APN
        
        Example with Firebase:
        
        FirebaseOptions options = new FirebaseOptions.Builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .setDatabaseUrl("https://yourproject.firebaseio.com")
            .build();
        FirebaseApp.initializeApp(options);
        
        Message fcmMessage = Message.builder()
            .putData("title", title)
            .putData("body", message)
            .setToken(deviceToken)
            .build();
        
        String response = FirebaseMessaging.getInstance().send(fcmMessage);
        */
        
        System.out.println("Push Notification Stub: " + title + " - " + message);
        return true;
    }
    
    /**
     * Create authenticated mail session
     */
    private static Session createMailSession() {
        Properties props = new Properties();
        props.put("mail.smtp.host", mailProperties.getProperty("mail.smtp.host", "smtp.gmail.com"));
        props.put("mail.smtp.port", mailProperties.getProperty("mail.smtp.port", "587"));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, fromPassword);
            }
        });
        
        return session;
    }
    
    /**
     * Test email configuration
     */
    public static void testEmailConfiguration(String testEmail) {
        String subject = "College Portal - Email Configuration Test";
        String body = "If you received this email, your mail configuration is working correctly!\n\n" +
                      "This is a test message from College Event Portal.";
        
        if (sendEmail(testEmail, subject, body)) {
            System.out.println("Test email sent successfully to: " + testEmail);
        } else {
            System.err.println("Test email failed. Check mail.properties configuration.");
        }
    }
}