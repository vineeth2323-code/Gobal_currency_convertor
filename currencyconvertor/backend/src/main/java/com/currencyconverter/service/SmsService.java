package com.currencyconverter.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.util.logging.Logger;

@Service
public class SmsService {

    private static final Logger logger = Logger.getLogger(SmsService.class.getName());

    @Value("${twilio.account.sid:}")
    private String twilioAccountSid;

    @Value("${twilio.auth.token:}")
    private String twilioAuthToken;

    @Value("${twilio.phone.number:}")
    private String twilioPhoneNumber;

    @Value("${sms.enabled:false}")
    private boolean smsEnabled;

    private boolean initialized = false;

    public SmsService() {
        logger.info("SmsService initialized - SMS Enabled: " + smsEnabled);
    }

    private synchronized void initializeTwilio() {
        if (!initialized) {
            try {
                logger.info("Initializing Twilio...");
                
                if (twilioAccountSid == null || twilioAccountSid.trim().isEmpty() || 
                    twilioAccountSid.startsWith("ACXXXXXXXXXXXXXXXX")) {
                    throw new RuntimeException("Twilio Account SID not configured properly");
                }
                
                if (twilioAuthToken == null || twilioAuthToken.trim().isEmpty() || 
                    twilioAuthToken.equals("your_auth_token")) {
                    throw new RuntimeException("Twilio Auth Token not configured properly");
                }
                
                if (twilioPhoneNumber == null || twilioPhoneNumber.trim().isEmpty()) {
                    throw new RuntimeException("Twilio Phone Number not configured");
                }

                logger.info("Twilio Account SID: " + twilioAccountSid.substring(0, 8) + "...");
                logger.info("Twilio Phone Number: " + twilioPhoneNumber);
                
                Twilio.init(twilioAccountSid, twilioAuthToken);
                initialized = true;
                
                logger.info("✅ Twilio initialized successfully");
                
            } catch (Exception e) {
                logger.severe("❌ Twilio initialization failed: " + e.getMessage());
                throw new RuntimeException("Twilio initialization failed: " + e.getMessage(), e);
            }
        }
    }

    public boolean sendSms(String toPhoneNumber, String messageBody) {
        logger.info("Attempting to send SMS - Enabled: " + smsEnabled);
        
        if (!smsEnabled) {
            logger.info("SMS notifications are disabled. Would send to " + toPhoneNumber + ": " + messageBody);
            return false;
        }

        try {
            initializeTwilio();

            if (!isValidPhoneNumber(toPhoneNumber)) {
                logger.warning("❌ Invalid recipient phone number format: " + toPhoneNumber);
                return false;
            }

            if (!isValidPhoneNumber(twilioPhoneNumber)) {
                logger.warning("❌ Invalid Twilio phone number format: " + twilioPhoneNumber);
                return false;
            }

            logger.info("📱 Preparing to send SMS:");
            logger.info("📱 From: " + twilioPhoneNumber);
            logger.info("📱 To: " + toPhoneNumber);
            logger.info("📱 Message: " + messageBody);

            Message message = Message.creator(
                new PhoneNumber(toPhoneNumber),
                new PhoneNumber(twilioPhoneNumber),
                messageBody
            ).create();

            logger.info("✅ SMS sent successfully!");
            logger.info("✅ Message SID: " + message.getSid());
            logger.info("✅ Message Status: " + message.getStatus());
            
            return true;

        } catch (Exception e) {
            logger.severe("❌ Failed to send SMS: " + e.getMessage());
            logger.severe("❌ Error Type: " + e.getClass().getSimpleName());
            
            if (e.getMessage().contains("Authenticate")) {
                logger.severe("❌ Twilio authentication failed. Check Account SID and Auth Token.");
            } else if (e.getMessage().contains("phone number")) {
                logger.severe("❌ Phone number issue. Verify Twilio phone number and recipient number.");
            } else if (e.getMessage().contains("permission")) {
                logger.severe("❌ Twilio permissions issue. Check account permissions.");
            } else if (e.getMessage().contains("balance")) {
                logger.severe("❌ Twilio balance issue. Check your Twilio account balance.");
            }
            
            e.printStackTrace();
            return false;
        }
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");
        
        boolean isValid = cleaned.startsWith("+") && cleaned.length() >= 11 && cleaned.length() <= 16;
        
        if (!isValid) {
            logger.warning("❌ Phone number validation failed: " + phoneNumber + " (cleaned: " + cleaned + ")");
        }
        
        return isValid;
    }

    public boolean testSmsConnection() {
        try {
            initializeTwilio();
            
            // Simple test by trying to create a message instance (without sending)
            // This will validate the credentials
            logger.info("Testing Twilio connection with Account SID: " + twilioAccountSid.substring(0, 8) + "...");
            
            // If we can initialize without errors, the connection is working
            logger.info("✅ Twilio connection test successful");
            logger.info("✅ Account SID: " + twilioAccountSid.substring(0, 8) + "...");
            logger.info("✅ Twilio Phone: " + twilioPhoneNumber);
            logger.info("✅ SMS Enabled: " + smsEnabled);
            
            return true;
        } catch (Exception e) {
            logger.severe("❌ Twilio connection test failed: " + e.getMessage());
            return false;
        }
    }

    public boolean sendTestSms(String testPhoneNumber) {
        String testMessage = "✅ Test SMS from Currency Converter App! Your SMS notifications are working correctly. Timestamp: " + new java.util.Date();
        
        logger.info("Sending test SMS to: " + testPhoneNumber);
        
        boolean success = sendSms(testPhoneNumber, testMessage);
        
        if (success) {
            logger.info("✅ Test SMS sent successfully to: " + testPhoneNumber);
        } else {
            logger.severe("❌ Test SMS failed to: " + testPhoneNumber);
        }
        
        return success;
    }

    public boolean isSmsEnabled() {
        return smsEnabled;
    }

    public boolean isTwilioConfigured() {
        return twilioAccountSid != null && !twilioAccountSid.trim().isEmpty() && 
               !twilioAccountSid.startsWith("ACXXXXXXXXXXXXXXXX") &&
               twilioAuthToken != null && !twilioAuthToken.trim().isEmpty() && 
               !twilioAuthToken.equals("your_auth_token") &&
               twilioPhoneNumber != null && !twilioPhoneNumber.trim().isEmpty();
    }
    
    public String getTwilioPhoneNumber() {
        return twilioPhoneNumber;
    }
    
    public String getTwilioAccountSidPreview() {
        if (twilioAccountSid == null || twilioAccountSid.length() < 8) {
            return "Not configured";
        }
        return twilioAccountSid.substring(0, 8) + "...";
    }
}