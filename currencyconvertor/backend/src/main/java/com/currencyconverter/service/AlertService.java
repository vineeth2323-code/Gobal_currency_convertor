package com.currencyconverter.service;

import com.currencyconverter.entity.CurrencyAlert;
import com.currencyconverter.entity.User;
import com.currencyconverter.repository.CurrencyAlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Service
@Transactional
public class AlertService {
    
    private static final Logger logger = Logger.getLogger(AlertService.class.getName());
    
    @Autowired
    private CurrencyAlertRepository alertRepository;
    
    @Autowired
    private CurrencyService currencyService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SmsService smsService;
    
    private static final double EQUAL_CONDITION_TOLERANCE = 0.005;
    
    // Method to create alert with multiple phone numbers
    public CurrencyAlert createAlert(String userId, String fromCurrency, String toCurrency, 
                                   Double targetRate, String conditionType, List<String> phoneNumbers) {
        try {
            logger.info("Creating alert for user: " + userId);
            
            if (!currencyService.isCurrencySupported(fromCurrency) || !currencyService.isCurrencySupported(toCurrency)) {
                throw new IllegalArgumentException("Invalid currency codes: " + fromCurrency + " to " + toCurrency);
            }
            
            if (!List.of("ABOVE", "BELOW", "EQUAL").contains(conditionType.toUpperCase())) {
                throw new IllegalArgumentException("Condition type must be ABOVE, BELOW, or EQUAL");
            }
            
            CurrencyAlert alert = new CurrencyAlert(userId, fromCurrency.toUpperCase(), 
                                                   toCurrency.toUpperCase(), targetRate, 
                                                   conditionType.toUpperCase());
            
            // Set multiple phone numbers if provided
            if (phoneNumbers != null && !phoneNumbers.isEmpty()) {
                List<String> validPhoneNumbers = new ArrayList<>();
                for (String phoneNumber : phoneNumbers) {
                    if (phoneNumber != null && !phoneNumber.trim().isEmpty() && isValidPhoneNumber(phoneNumber.trim())) {
                        validPhoneNumbers.add(phoneNumber.trim());
                        logger.info("📱 Added phone number: " + maskPhoneNumber(phoneNumber));
                    } else {
                        logger.warning("⚠️ Invalid phone number format provided: " + phoneNumber);
                    }
                }
                alert.setPhoneNumbers(validPhoneNumbers);
                
                if (!validPhoneNumbers.isEmpty()) {
                    alert.setSmsEnabled(true);
                    logger.info("✅ Alert created with " + validPhoneNumbers.size() + " phone numbers");
                }
            }
            
            CurrencyAlert savedAlert = alertRepository.save(alert);
            
            logger.info("✅ Alert created successfully - ID: " + savedAlert.getId() + " for user: " + userId);
            
            checkSingleAlert(savedAlert);
            
            return savedAlert;
            
        } catch (Exception e) {
            logger.severe("❌ Error creating alert: " + e.getMessage());
            throw new RuntimeException("Failed to create alert: " + e.getMessage());
        }
    }
    
    // Overloaded method for backward compatibility
    public CurrencyAlert createAlert(String userId, String fromCurrency, String toCurrency, 
                                   Double targetRate, String conditionType, String phoneNumber) {
        List<String> phoneNumbers = null;
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            phoneNumbers = List.of(phoneNumber.trim());
        }
        return createAlert(userId, fromCurrency, toCurrency, targetRate, conditionType, phoneNumbers);
    }
    
    // NEW: Method to add phone numbers to existing alert
    public CurrencyAlert addPhoneNumbersToAlert(Long alertId, List<String> phoneNumbers) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            if (phoneNumbers != null && !phoneNumbers.isEmpty()) {
                int addedCount = 0;
                for (String phoneNumber : phoneNumbers) {
                    if (phoneNumber != null && !phoneNumber.trim().isEmpty() && isValidPhoneNumber(phoneNumber.trim())) {
                        alert.addPhoneNumber(phoneNumber.trim());
                        addedCount++;
                        logger.info("📱 Added phone number to alert " + alertId + ": " + maskPhoneNumber(phoneNumber));
                    }
                }
                
                if (addedCount > 0) {
                    alert.setSmsEnabled(true);
                    CurrencyAlert updatedAlert = alertRepository.save(alert);
                    logger.info("✅ Added " + addedCount + " phone numbers to alert " + alertId);
                    return updatedAlert;
                }
            }
            
            return alert;
            
        } catch (Exception e) {
            logger.severe("Error adding phone numbers to alert: " + e.getMessage());
            throw new RuntimeException("Failed to add phone numbers to alert");
        }
    }
    
    // NEW: Method to remove phone number from alert
    public CurrencyAlert removePhoneNumberFromAlert(Long alertId, String phoneNumber) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            alert.removePhoneNumber(phoneNumber);
            
            // If no phone numbers left, disable SMS
            if (alert.getPhoneNumbers().isEmpty()) {
                alert.setSmsEnabled(false);
            }
            
            CurrencyAlert updatedAlert = alertRepository.save(alert);
            logger.info("✅ Removed phone number from alert " + alertId + ": " + maskPhoneNumber(phoneNumber));
            
            return updatedAlert;
            
        } catch (Exception e) {
            logger.severe("Error removing phone number from alert: " + e.getMessage());
            throw new RuntimeException("Failed to remove phone number from alert");
        }
    }
    
    // NEW: Method to update SMS settings
    public CurrencyAlert updateAlertSmsSettings(Long alertId, Boolean smsEnabled, List<String> phoneNumbers) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            if (smsEnabled != null) {
                alert.setSmsEnabled(smsEnabled);
            }
            
            if (phoneNumbers != null) {
                List<String> validPhoneNumbers = new ArrayList<>();
                for (String phoneNumber : phoneNumbers) {
                    if (phoneNumber != null && !phoneNumber.trim().isEmpty() && isValidPhoneNumber(phoneNumber.trim())) {
                        validPhoneNumbers.add(phoneNumber.trim());
                    }
                }
                alert.setPhoneNumbers(validPhoneNumbers);
                
                // Enable SMS if phone numbers are provided
                if (!validPhoneNumbers.isEmpty()) {
                    alert.setSmsEnabled(true);
                }
            }
            
            CurrencyAlert updatedAlert = alertRepository.save(alert);
            logger.info("✅ Updated SMS settings for alert " + alertId);
            
            return updatedAlert;
            
        } catch (Exception e) {
            logger.severe("Error updating alert SMS settings: " + e.getMessage());
            throw new RuntimeException("Failed to update alert SMS settings");
        }
    }
    
    public List<CurrencyAlert> getUserAlerts(String userId) {
        try {
            return alertRepository.findByUserId(userId);
        } catch (Exception e) {
            logger.severe("Error fetching user alerts: " + e.getMessage());
            throw new RuntimeException("Failed to fetch alerts");
        }
    }
    
    public List<CurrencyAlert> getActiveUserAlerts(String userId) {
        try {
            return alertRepository.findByUserIdAndIsActiveTrue(userId);
        } catch (Exception e) {
            logger.severe("Error fetching active alerts: " + e.getMessage());
            throw new RuntimeException("Failed to fetch active alerts");
        }
    }
    
    public List<CurrencyAlert> getTriggeredUserAlerts(String userId) {
        try {
            List<CurrencyAlert> allAlerts = alertRepository.findByUserId(userId);
            return allAlerts.stream()
                    .filter(CurrencyAlert::getIsTriggered)
                    .toList();
        } catch (Exception e) {
            logger.severe("Error fetching triggered alerts: " + e.getMessage());
            throw new RuntimeException("Failed to fetch triggered alerts");
        }
    }
    
    public CurrencyAlert updateAlert(Long alertId, Double targetRate, String conditionType, Boolean isActive) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            if (targetRate != null) alert.setTargetRate(targetRate);
            if (conditionType != null) alert.setConditionType(conditionType.toUpperCase());
            if (isActive != null) {
                alert.setIsActive(isActive);
                if (isActive && alert.getIsTriggered()) {
                    alert.setIsTriggered(false);
                    alert.setTriggeredAt(null);
                    alert.setNotificationMessage(null);
                }
            }
            
            CurrencyAlert updatedAlert = alertRepository.save(alert);
            
            if (updatedAlert.getIsActive() && !updatedAlert.getIsTriggered()) {
                checkSingleAlert(updatedAlert);
            }
            
            return updatedAlert;
            
        } catch (Exception e) {
            logger.severe("Error updating alert: " + e.getMessage());
            throw new RuntimeException("Failed to update alert");
        }
    }
    
    public void deleteAlert(Long alertId) {
        try {
            alertRepository.deleteById(alertId);
            logger.info("Alert deleted: " + alertId);
        } catch (Exception e) {
            logger.severe("Error deleting alert: " + e.getMessage());
            throw new RuntimeException("Failed to delete alert");
        }
    }
    
    public void toggleAlert(Long alertId, Boolean isActive) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            alert.setIsActive(isActive);
            
            if (isActive && alert.getIsTriggered()) {
                alert.setIsTriggered(false);
                alert.setTriggeredAt(null);
                alert.setNotificationMessage(null);
            }
            
            CurrencyAlert updatedAlert = alertRepository.save(alert);
            
            if (isActive && !updatedAlert.getIsTriggered()) {
                checkSingleAlert(updatedAlert);
            }
            
        } catch (Exception e) {
            logger.severe("Error toggling alert: " + e.getMessage());
            throw new RuntimeException("Failed to toggle alert");
        }
    }
    
    @Scheduled(fixedRate = 30000)
    public void checkAlerts() {
        try {
            List<CurrencyAlert> activeAlerts = alertRepository.findByIsActiveTrueAndIsTriggeredFalse();
            
            if (activeAlerts.isEmpty()) {
                logger.info("No active alerts to check");
                return;
            }
            
            logger.info("=== ALERT CHECK STARTED ===");
            logger.info("Checking " + activeAlerts.size() + " active alerts...");
            
            int triggeredCount = 0;
            for (CurrencyAlert alert : activeAlerts) {
                if (checkSingleAlert(alert)) {
                    triggeredCount++;
                }
            }
            
            logger.info("Alert check completed. Triggered: " + triggeredCount + " alerts");
            logger.info("=== ALERT CHECK FINISHED ===");
            
        } catch (Exception e) {
            logger.severe("Error in scheduled alert check: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void manuallyCheckAlerts() {
        logger.info("MANUAL ALERT CHECK TRIGGERED");
        checkAlerts();
    }
    
    private boolean checkSingleAlert(CurrencyAlert alert) {
        try {
            logger.info("🔍 Checking alert " + alert.getId() + ": " + 
                       alert.getFromCurrency() + "/" + alert.getToCurrency() + 
                       " " + alert.getConditionType() + " " + alert.getTargetRate());
            
            if (alert.getIsTriggered() || !alert.getIsActive()) {
                logger.info("⏭️ Alert " + alert.getId() + " is already triggered or inactive. Skipping.");
                return false;
            }
            
            alert.setLastCheckedAt(LocalDateTime.now());
            
            Double currentRate = currencyService.getDirectExchangeRate(
                alert.getFromCurrency(), alert.getToCurrency());
            
            if (currentRate == null) {
                logger.warning("⚠️ Could not fetch rate for " + alert.getFromCurrency() + " to " + alert.getToCurrency());
                alertRepository.save(alert);
                return false;
            }
            
            logger.info("💹 Current rate for " + alert.getFromCurrency() + "/" + alert.getToCurrency() + 
                       ": " + currentRate + " (Target: " + alert.getTargetRate() + ")");
            
            boolean isTriggered = false;
            String message = "";
            
            switch (alert.getConditionType().toUpperCase()) {
                case "ABOVE":
                    isTriggered = currentRate > alert.getTargetRate();
                    message = String.format("🚨 Alert! %s/%s rate is now %.4f (above your target of %.4f)",
                        alert.getFromCurrency(), alert.getToCurrency(), currentRate, alert.getTargetRate());
                    break;
                    
                case "BELOW":
                    isTriggered = currentRate < alert.getTargetRate();
                    message = String.format("🚨 Alert! %s/%s rate is now %.4f (below your target of %.4f)",
                        alert.getFromCurrency(), alert.getToCurrency(), currentRate, alert.getTargetRate());
                    break;
                    
                case "EQUAL":
                    double percentageDifference = Math.abs((currentRate - alert.getTargetRate()) / alert.getTargetRate()) * 100;
                    isTriggered = percentageDifference <= (EQUAL_CONDITION_TOLERANCE * 100);
                    if (isTriggered) {
                        message = String.format("🚨 Alert! %s/%s rate is now %.4f (very close to your target of %.4f, difference: %.2f%%)",
                            alert.getFromCurrency(), alert.getToCurrency(), currentRate, alert.getTargetRate(), percentageDifference);
                    }
                    break;
                    
                default:
                    logger.warning("⚠️ Unknown condition type: " + alert.getConditionType());
                    alertRepository.save(alert);
                    return false;
            }
            
            logger.info("🔔 Alert " + alert.getId() + " - Condition: " + alert.getConditionType() + 
                       ", Current: " + currentRate + ", Target: " + alert.getTargetRate() + 
                       ", Triggered: " + isTriggered);
            
            if (isTriggered) {
                alert.setIsTriggered(true);
                alert.setTriggeredAt(LocalDateTime.now());
                alert.setTriggeredCount(alert.getTriggeredCount() + 1);
                alert.setNotificationMessage(message);
                
                CurrencyAlert updatedAlert = alertRepository.save(alert);
                
                logger.info("🎯🎯🎯 ALERT TRIGGERED SUCCESSFULLY 🎯🎯🎯");
                logger.info("🎯 Alert ID: " + updatedAlert.getId());
                logger.info("🎯 Currency Pair: " + updatedAlert.getFromCurrency() + "/" + updatedAlert.getToCurrency());
                logger.info("🎯 Condition: " + updatedAlert.getConditionType() + " " + updatedAlert.getTargetRate());
                logger.info("🎯 Current Rate: " + currentRate);
                logger.info("🎯 Trigger Count: " + updatedAlert.getTriggeredCount());
                logger.info("🎯 Message: " + message);
                
                // Send SMS notifications to multiple numbers
                boolean smsSent = sendSmsNotification(alert, currentRate);
                
                if (smsSent) {
                    logger.info("✅ SMS notifications sent successfully for alert " + alert.getId());
                } else {
                    logger.warning("⚠️ SMS notifications failed for alert " + alert.getId());
                }
                
                sendNotification(alert.getUserId(), message);
                return true;
            } else {
                alertRepository.save(alert);
            }
            
        } catch (Exception e) {
            logger.severe("❌ Error checking alert " + alert.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Enhanced SMS notification for triggered alert - sends to multiple numbers
     * Returns true if at least one SMS was sent successfully, false otherwise
     */
    private boolean sendSmsNotification(CurrencyAlert alert, Double currentRate) {
        try {
            String smsMessage = String.format(
                "Currency Alert! %s to %s rate is now %.4f (%s your target of %.4f).",
                alert.getFromCurrency(),
                alert.getToCurrency(),
                currentRate,
                getConditionText(alert.getConditionType()),
                alert.getTargetRate()
            );
            
            logger.info("📱 Preparing to send SMS for alert " + alert.getId());
            
        boolean anySmsSent = false;
        int totalSent = 0;
        
        // Priority 1: Send to all phone numbers in the alert
        if (alert.getSmsEnabled() != null && alert.getSmsEnabled() && 
            alert.getPhoneNumbers() != null && !alert.getPhoneNumbers().isEmpty()) {
            
            logger.info("📱 Sending to " + alert.getPhoneNumbers().size() + " alert-specific phone numbers");
            
            for (String phoneNumber : alert.getPhoneNumbers()) {
                if (isValidPhoneNumber(phoneNumber)) {
                    boolean sent = smsService.sendSms(phoneNumber, smsMessage);
                    if (sent) {
                        totalSent++;
                        anySmsSent = true;
                        logger.info("✅ SMS sent to: " + maskPhoneNumber(phoneNumber));
                        
                        // Update SMS sent count
                        alert.incrementSmsSentCount();
                    } else {
                        logger.warning("⚠️ Failed to send SMS to: " + maskPhoneNumber(phoneNumber));
                    }
                }
            }
            
            if (totalSent > 0) {
                alertRepository.save(alert); // Save updated SMS count
                logger.info("✅ Successfully sent " + totalSent + " SMS messages for alert " + alert.getId());
            }
        }
        
        // Priority 2: If no phone numbers in alert, try to get from user profile
        if (!anySmsSent) {
            try {
                User user = userService.getUser(alert.getUserId());
                if (user.getPhoneNumber() != null && 
                    user.getIsPhoneVerified() != null && 
                    user.getIsPhoneVerified() && 
                    user.getNotificationEnabled() != null && 
                    user.getNotificationEnabled()) {
                    
                    logger.info("📱 Using user's registered phone: " + maskPhoneNumber(user.getPhoneNumber()));
                    boolean sent = smsService.sendSms(user.getPhoneNumber(), smsMessage);
                    if (sent) {
                        anySmsSent = true;
                        alert.incrementSmsSentCount();
                        alertRepository.save(alert);
                        logger.info("✅ SMS sent to user's registered phone");
                    } else {
                        logger.warning("⚠️ Failed to send to user's registered phone");
                    }
                } else {
                    logger.info("ℹ️ No verified phone number found for user: " + alert.getUserId());
                }
            } catch (Exception userException) {
                logger.info("ℹ️ User not found or error fetching user profile: " + alert.getUserId());
            }
        }
        
        if (!anySmsSent) {
            logger.warning("❌ No SMS sent for alert " + alert.getId() + " - no valid phone numbers available");
        }
        
        return anySmsSent;
            
        } catch (Exception smsException) {
            logger.severe("❌ Failed to send SMS: " + smsException.getMessage());
            return false;
        }
    }
    
    private String getConditionText(String conditionType) {
        switch (conditionType.toUpperCase()) {
            case "ABOVE": return "above";
            case "BELOW": return "below";
            case "EQUAL": return "equal to";
            default: return conditionType.toLowerCase();
        }
    }
    
    private void sendNotification(String userId, String message) {
        logger.info("📢 Notification for user " + userId + ": " + message);
    }
    
    public long getUserActiveAlertCount(String userId) {
        return alertRepository.countByUserIdAndIsActiveTrue(userId);
    }
    
    public long getUserTriggeredAlertCount(String userId) {
        List<CurrencyAlert> userAlerts = alertRepository.findByUserId(userId);
        return userAlerts.stream().filter(CurrencyAlert::getIsTriggered).count();
    }
    
    // NEW: Get SMS enabled alerts count
    public long getUserSmsEnabledAlertCount(String userId) {
        List<CurrencyAlert> userAlerts = alertRepository.findByUserId(userId);
        return userAlerts.stream()
                .filter(alert -> alert.getSmsEnabled() != null && alert.getSmsEnabled())
                .count();
    }
    
    public CurrencyAlert resetAlert(Long alertId) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            alert.setIsTriggered(false);
            alert.setTriggeredAt(null);
            alert.setNotificationMessage(null);
            alert.setIsActive(true);
            
            CurrencyAlert resetAlert = alertRepository.save(alert);
            
            logger.info("Alert reset successfully: " + alertId);
            
            return resetAlert;
            
        } catch (Exception e) {
            logger.severe("Error resetting alert: " + e.getMessage());
            throw new RuntimeException("Failed to reset alert");
        }
    }
    
    public void simulateRateChange(String fromCurrency, String toCurrency, Double newRate) {
        logger.info("🧪 SIMULATING RATE CHANGE: " + fromCurrency + "/" + toCurrency + " = " + newRate);
        
        List<CurrencyAlert> alerts = alertRepository.findActiveAlertsForCurrencyPair(fromCurrency, toCurrency);
        logger.info("Found " + alerts.size() + " active alerts for " + fromCurrency + "/" + toCurrency);
        
        for (CurrencyAlert alert : alerts) {
            logger.info("Checking alert " + alert.getId() + " with simulated rate: " + newRate);
        }
    }
    
    public CurrencyAlert forceTriggerAlert(Long alertId) {
        try {
            CurrencyAlert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new RuntimeException("Alert not found"));
            
            Double currentRate = currencyService.getDirectExchangeRate(
                alert.getFromCurrency(), alert.getToCurrency());
            
            String message = String.format("🚨 TEST ALERT! %s/%s rate is now %.4f (target: %.4f)",
                alert.getFromCurrency(), alert.getToCurrency(), currentRate != null ? currentRate : 0.0, alert.getTargetRate());
            
            alert.setIsTriggered(true);
            alert.setTriggeredAt(LocalDateTime.now());
            alert.setTriggeredCount(alert.getTriggeredCount() + 1);
            alert.setNotificationMessage(message);
            alert.setLastCheckedAt(LocalDateTime.now());
            
            CurrencyAlert triggeredAlert = alertRepository.save(alert);
            
            sendSmsNotification(alert, currentRate != null ? currentRate : 0.0);
            
            logger.info("Force triggered alert: " + alertId);
            
            return triggeredAlert;
            
        } catch (Exception e) {
            logger.severe("Error force triggering alert: " + e.getMessage());
            throw new RuntimeException("Failed to force trigger alert");
        }
    }
    
    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String cleaned = phone.replaceAll("[^\\d+]", "");
        return cleaned.startsWith("+") && cleaned.length() >= 11 && cleaned.length() <= 16;
    }
    
    private String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < 4) return "***";
        return "***" + phone.substring(phone.length() - 4);
    }
}