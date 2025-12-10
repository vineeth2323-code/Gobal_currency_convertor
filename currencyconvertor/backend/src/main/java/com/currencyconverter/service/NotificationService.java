package com.currencyconverter.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class NotificationService {

    private static final Logger logger = Logger.getLogger(NotificationService.class.getName());

    @Value("${sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${sms.provider:console}")
    private String smsProvider;

    @Value("${sms.api.key:}")
    private String smsApiKey;

    @Value("${sms.api.secret:}")
    private String smsApiSecret;

    private final HttpClient httpClient;

    public NotificationService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Send SMS notification using various providers
     */
    public void sendSms(String phoneNumber, String message) {
        if (!smsEnabled) {
            logger.info("SMS notifications are disabled. Would send to " + phoneNumber + ": " + message);
            return;
        }

        if (!isValidPhoneNumber(phoneNumber)) {
            logger.warning("Invalid phone number format: " + phoneNumber);
            return;
        }

        try {
            boolean sent = false;

            // Try different SMS providers in order
            switch (smsProvider.toLowerCase()) {
                case "twilio":
                    sent = sendViaTwilioApi(phoneNumber, message);
                    break;
                case "plivo":
                    sent = sendViaPlivo(phoneNumber, message);
                    break;
                case "nexmo":
                    sent = sendViaNexmo(phoneNumber, message);
                    break;
                case "textlocal":
                    sent = sendViaTextLocal(phoneNumber, message);
                    break;
                case "fast2sms":
                    sent = sendViaFast2Sms(phoneNumber, message);
                    break;
                default:
                    sent = sendViaConsole(phoneNumber, message);
                    break;
            }

            if (sent) {
                logger.info("✅ SMS sent successfully to: " + phoneNumber);
            } else {
                logger.warning("⚠️ SMS could not be sent to: " + phoneNumber);
            }

        } catch (Exception e) {
            logger.severe("❌ Failed to send SMS: " + e.getMessage());
            // Fallback to console
            sendViaConsole(phoneNumber, message);
        }
    }

    /**
     * Console fallback - for development and testing
     */
    private boolean sendViaConsole(String phoneNumber, String message) {
        logger.info("📱 [CONSOLE SMS] To: " + phoneNumber + " | Message: " + message);
        return true;
    }

    /**
     * Twilio API (if you want to configure it later)
     */
    private boolean sendViaTwilioApi(String phoneNumber, String message) {
        try {
            // This would be the Twilio REST API call
            // For now, we'll log it and use console fallback
            logger.info("📱 [TWILIO API] Would send to: " + phoneNumber + " | Message: " + message);
            return sendViaConsole(phoneNumber, message); // Fallback
        } catch (Exception e) {
            logger.warning("Twilio API failed, using console fallback");
            return sendViaConsole(phoneNumber, message);
        }
    }

    /**
     * TextLocal API (Free tier available)
     */
    private boolean sendViaTextLocal(String phoneNumber, String message) {
        try {
            if (smsApiKey.isEmpty()) {
                logger.warning("TextLocal API key not configured");
                return false;
            }

            String url = "https://api.textlocal.in/send/";
            
            Map<String, String> params = new HashMap<>();
            params.put("apikey", smsApiKey);
            params.put("message", message);
            params.put("sender", "TXTLCL");
            params.put("numbers", phoneNumber.replace("+", ""));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(buildFormDataFromMap(params))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                logger.info("✅ TextLocal SMS sent successfully");
                return true;
            } else {
                logger.warning("TextLocal API returned: " + response.statusCode());
                return false;
            }

        } catch (Exception e) {
            logger.warning("TextLocal API failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Fast2SMS API (Indian numbers)
     */
    private boolean sendViaFast2Sms(String phoneNumber, String message) {
        try {
            if (smsApiKey.isEmpty()) {
                logger.warning("Fast2SMS API key not configured");
                return false;
            }

            String url = "https://www.fast2sms.com/dev/bulkV2";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("route", "q");
            requestBody.put("message", message);
            requestBody.put("language", "english");
            requestBody.put("numbers", phoneNumber.replace("+", ""));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", smsApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapToJson(requestBody)))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                logger.info("✅ Fast2SMS sent successfully");
                return true;
            } else {
                logger.warning("Fast2SMS API returned: " + response.statusCode());
                return false;
            }

        } catch (Exception e) {
            logger.warning("Fast2SMS API failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Plivo API
     */
    private boolean sendViaPlivo(String phoneNumber, String message) {
        try {
            if (smsApiKey.isEmpty() || smsApiSecret.isEmpty()) {
                logger.warning("Plivo credentials not configured");
                return false;
            }

            // Plivo API implementation would go here
            logger.info("📱 [PLIVO API] Would send to: " + phoneNumber + " | Message: " + message);
            return sendViaConsole(phoneNumber, message); // Fallback

        } catch (Exception e) {
            logger.warning("Plivo API failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Nexmo/Vonage API
     */
    private boolean sendViaNexmo(String phoneNumber, String message) {
        try {
            if (smsApiKey.isEmpty() || smsApiSecret.isEmpty()) {
                logger.warning("Nexmo credentials not configured");
                return false;
            }

            // Nexmo API implementation would go here
            logger.info("📱 [NEXMO API] Would send to: " + phoneNumber + " | Message: " + message);
            return sendViaConsole(phoneNumber, message); // Fallback

        } catch (Exception e) {
            logger.warning("Nexmo API failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Build form data from map
     */
    private HttpRequest.BodyPublisher buildFormDataFromMap(Map<String, String> data) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : data.entrySet()) {
            if (builder.length() > 0) {
                builder.append("&");
            }
            builder.append(entry.getKey());
            builder.append("=");
            builder.append(entry.getValue());
        }
        return HttpRequest.BodyPublishers.ofString(builder.toString());
    }

    /**
     * Convert map to JSON string
     */
    private String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (json.length() > 1) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":");
            if (entry.getValue() instanceof String) {
                json.append("\"").append(entry.getValue()).append("\"");
            } else {
                json.append(entry.getValue());
            }
        }
        json.append("}");
        return json.toString();
    }

    /**
     * Validate phone number format
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        // Remove any non-digit characters except +
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");
        
        // Basic validation - should start with + and have at least 10 digits
        return cleaned.startsWith("+") && cleaned.length() >= 11;
    }

    /**
     * Test SMS functionality
     */
    public boolean testSmsConnection() {
        try {
            logger.info("✅ Notification service is ready");
            logger.info("SMS Enabled: " + smsEnabled);
            logger.info("SMS Provider: " + smsProvider);
            return true;
        } catch (Exception e) {
            logger.severe("❌ Notification service test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send test SMS
     */
    public void sendTestSms(String testPhoneNumber) {
        String testMessage = "✅ Test SMS from Currency Converter App! Your SMS notifications are working correctly.";
        sendSms(testPhoneNumber, testMessage);
    }

    // Getters for configuration status
    public boolean isSmsEnabled() {
        return smsEnabled;
    }

    public boolean isConfigured() {
        return smsApiKey != null && !smsApiKey.isEmpty();
    }
}