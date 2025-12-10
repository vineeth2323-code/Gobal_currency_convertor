package com.currencyconverter.controller;

import com.currencyconverter.entity.CurrencyAlert;
import com.currencyconverter.service.AlertService;
import com.currencyconverter.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private SmsService smsService;
    
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createAlert(@RequestBody Map<String, Object> request) {
        try {
            String userId = (String) request.get("userId");
            String fromCurrency = (String) request.get("fromCurrency");
            String toCurrency = (String) request.get("toCurrency");
            Double targetRate = Double.parseDouble(request.get("targetRate").toString());
            String conditionType = (String) request.get("conditionType");
            
            // Support both single phone number and multiple phone numbers
            List<String> phoneNumbers = new ArrayList<>();
            
            // Check for single phone number (backward compatibility)
            if (request.get("phoneNumber") != null) {
                String singlePhone = (String) request.get("phoneNumber");
                if (singlePhone != null && !singlePhone.trim().isEmpty()) {
                    phoneNumbers.add(singlePhone.trim());
                }
            }
            
            // Check for multiple phone numbers
            if (request.get("phoneNumbers") != null) {
                @SuppressWarnings("unchecked")
                List<String> multiplePhones = (List<String>) request.get("phoneNumbers");
                if (multiplePhones != null) {
                    for (String phone : multiplePhones) {
                        if (phone != null && !phone.trim().isEmpty() && !phoneNumbers.contains(phone.trim())) {
                            phoneNumbers.add(phone.trim());
                        }
                    }
                }
            }
            
            CurrencyAlert alert = alertService.createAlert(userId, fromCurrency, toCurrency, targetRate, conditionType, phoneNumbers);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", alert);
            response.put("message", "Alert created successfully" + 
                (!phoneNumbers.isEmpty() ? " with SMS notifications to " + phoneNumbers.size() + " numbers" : ""));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // NEW: Add phone numbers to existing alert
    @PostMapping("/{alertId}/add-phone-numbers")
    public ResponseEntity<Map<String, Object>> addPhoneNumbersToAlert(
            @PathVariable Long alertId,
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<String> phoneNumbers = (List<String>) request.get("phoneNumbers");
            
            if (phoneNumbers == null || phoneNumbers.isEmpty()) {
                throw new IllegalArgumentException("Phone numbers list is required");
            }
            
            CurrencyAlert alert = alertService.addPhoneNumbersToAlert(alertId, phoneNumbers);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", alert);
            response.put("message", "Added " + phoneNumbers.size() + " phone numbers to alert");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // NEW: Remove phone number from alert
    @PostMapping("/{alertId}/remove-phone-number")
    public ResponseEntity<Map<String, Object>> removePhoneNumberFromAlert(
            @PathVariable Long alertId,
            @RequestBody Map<String, Object> request) {
        try {
            String phoneNumber = (String) request.get("phoneNumber");
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("Phone number is required");
            }
            
            CurrencyAlert alert = alertService.removePhoneNumberFromAlert(alertId, phoneNumber);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", alert);
            response.put("message", "Removed phone number from alert");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // NEW: Update SMS settings for alert
    @PutMapping("/{alertId}/sms-settings")
    public ResponseEntity<Map<String, Object>> updateAlertSmsSettings(
            @PathVariable Long alertId,
            @RequestBody Map<String, Object> request) {
        try {
            Boolean smsEnabled = request.get("smsEnabled") != null ? 
                Boolean.parseBoolean(request.get("smsEnabled").toString()) : null;
            
            @SuppressWarnings("unchecked")
            List<String> phoneNumbers = (List<String>) request.get("phoneNumbers");
            
            CurrencyAlert alert = alertService.updateAlertSmsSettings(alertId, smsEnabled, phoneNumbers);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", alert);
            response.put("message", "Updated SMS settings for alert");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserAlerts(@PathVariable String userId) {
        try {
            List<CurrencyAlert> alerts = alertService.getUserAlerts(userId);
            
            // Calculate SMS statistics
            long smsEnabledCount = alertService.getUserSmsEnabledAlertCount(userId);
            long totalPhoneNumbers = alerts.stream()
                    .filter(alert -> alert.getPhoneNumbers() != null)
                    .mapToLong(alert -> alert.getPhoneNumbers().size())
                    .sum();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alerts", alerts);
            response.put("count", alerts.size());
            response.put("activeCount", alertService.getUserActiveAlertCount(userId));
            response.put("triggeredCount", alertService.getUserTriggeredAlertCount(userId));
            response.put("smsEnabledCount", smsEnabledCount);
            response.put("totalPhoneNumbers", totalPhoneNumbers);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fetch alerts");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<Map<String, Object>> getActiveUserAlerts(@PathVariable String userId) {
        try {
            List<CurrencyAlert> alerts = alertService.getActiveUserAlerts(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alerts", alerts);
            response.put("count", alerts.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fetch active alerts");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/user/{userId}/triggered")
    public ResponseEntity<Map<String, Object>> getTriggeredUserAlerts(@PathVariable String userId) {
        try {
            List<CurrencyAlert> alerts = alertService.getTriggeredUserAlerts(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alerts", alerts);
            response.put("count", alerts.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fetch triggered alerts");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @PutMapping("/{alertId}")
    public ResponseEntity<Map<String, Object>> updateAlert(
            @PathVariable Long alertId,
            @RequestBody Map<String, Object> request) {
        try {
            Double targetRate = request.get("targetRate") != null ? 
                Double.parseDouble(request.get("targetRate").toString()) : null;
            String conditionType = (String) request.get("conditionType");
            Boolean isActive = request.get("isActive") != null ? 
                Boolean.parseBoolean(request.get("isActive").toString()) : null;
            
            CurrencyAlert updatedAlert = alertService.updateAlert(alertId, targetRate, conditionType, isActive);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", updatedAlert);
            response.put("message", "Alert updated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @DeleteMapping("/{alertId}")
    public ResponseEntity<Map<String, Object>> deleteAlert(@PathVariable Long alertId) {
        try {
            alertService.deleteAlert(alertId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Alert deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/{alertId}/toggle")
    public ResponseEntity<Map<String, Object>> toggleAlert(
            @PathVariable Long alertId,
            @RequestBody Map<String, Object> request) {
        try {
            Boolean isActive = Boolean.parseBoolean(request.get("isActive").toString());
            
            alertService.toggleAlert(alertId, isActive);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Alert " + (isActive ? "activated" : "deactivated") + " successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<Map<String, Object>> getUserAlertStats(@PathVariable String userId) {
        try {
            List<CurrencyAlert> allAlerts = alertService.getUserAlerts(userId);
            List<CurrencyAlert> activeAlerts = alertService.getActiveUserAlerts(userId);
            List<CurrencyAlert> triggeredAlerts = alertService.getTriggeredUserAlerts(userId);
            
            // Calculate phone number statistics
            long totalPhoneNumbers = allAlerts.stream()
                    .filter(alert -> alert.getPhoneNumbers() != null)
                    .mapToLong(alert -> alert.getPhoneNumbers().size())
                    .sum();
            
            long smsEnabledCount = alertService.getUserSmsEnabledAlertCount(userId);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalAlerts", allAlerts.size());
            stats.put("activeAlerts", activeAlerts.size());
            stats.put("triggeredAlerts", triggeredAlerts.size());
            stats.put("inactiveAlerts", allAlerts.size() - activeAlerts.size());
            stats.put("smsEnabledCount", smsEnabledCount);
            stats.put("totalPhoneNumbers", totalPhoneNumbers);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fetch alert statistics");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @PostMapping("/{alertId}/reset")
    public ResponseEntity<Map<String, Object>> resetAlert(@PathVariable Long alertId) {
        try {
            CurrencyAlert alert = alertService.resetAlert(alertId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Alert reset successfully");
            response.put("alert", alert);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to reset alert");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/check-now")
    public ResponseEntity<Map<String, Object>> checkAlertsNow() {
        try {
            alertService.manuallyCheckAlerts();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Manual alert check completed");
            response.put("timestamp", new java.util.Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/debug/simulate-rate")
    public ResponseEntity<Map<String, Object>> simulateRateChange(
            @RequestBody Map<String, Object> request) {
        try {
            String fromCurrency = (String) request.get("fromCurrency");
            String toCurrency = (String) request.get("toCurrency");
            Double newRate = Double.parseDouble(request.get("newRate").toString());
            
            alertService.simulateRateChange(fromCurrency, toCurrency, newRate);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Rate simulation completed");
            response.put("fromCurrency", fromCurrency);
            response.put("toCurrency", toCurrency);
            response.put("simulatedRate", newRate);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/{alertId}/force-trigger")
    public ResponseEntity<Map<String, Object>> forceTriggerAlert(@PathVariable Long alertId) {
        try {
            CurrencyAlert alert = alertService.forceTriggerAlert(alertId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alert", alert);
            response.put("message", "Alert force triggered successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/{alertId}/debug")
    public ResponseEntity<Map<String, Object>> debugAlert(@PathVariable Long alertId) {
        try {
            Map<String, Object> debugInfo = new HashMap<>();
            
            debugInfo.put("success", true);
            debugInfo.put("message", "Debug information for alert " + alertId);
            debugInfo.put("timestamp", new java.util.Date());
            
            return ResponseEntity.ok(debugInfo);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/user/{userId}/detailed-stats")
    public ResponseEntity<Map<String, Object>> getDetailedAlertStats(@PathVariable String userId) {
        try {
            List<CurrencyAlert> allAlerts = alertService.getUserAlerts(userId);
            List<CurrencyAlert> activeAlerts = alertService.getActiveUserAlerts(userId);
            List<CurrencyAlert> triggeredAlerts = alertService.getTriggeredUserAlerts(userId);
            
            long aboveCount = allAlerts.stream().filter(a -> "ABOVE".equals(a.getConditionType())).count();
            long belowCount = allAlerts.stream().filter(a -> "BELOW".equals(a.getConditionType())).count();
            long equalCount = allAlerts.stream().filter(a -> "EQUAL".equals(a.getConditionType())).count();
            
            Map<String, Long> currencyPairCount = new HashMap<>();
            for (CurrencyAlert alert : allAlerts) {
                String pair = alert.getFromCurrency() + "/" + alert.getToCurrency();
                currencyPairCount.put(pair, currencyPairCount.getOrDefault(pair, 0L) + 1);
            }
            
            long smsEnabledCount = alertService.getUserSmsEnabledAlertCount(userId);
            long totalPhoneNumbers = allAlerts.stream()
                    .filter(alert -> alert.getPhoneNumbers() != null)
                    .mapToLong(alert -> alert.getPhoneNumbers().size())
                    .sum();
            
            // Calculate SMS sent statistics
            long totalSmsSent = allAlerts.stream()
                    .filter(alert -> alert.getSmsSentCount() != null)
                    .mapToLong(CurrencyAlert::getSmsSentCount)
                    .sum();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalAlerts", allAlerts.size());
            stats.put("activeAlerts", activeAlerts.size());
            stats.put("triggeredAlerts", triggeredAlerts.size());
            stats.put("inactiveAlerts", allAlerts.size() - activeAlerts.size());
            stats.put("aboveConditionCount", aboveCount);
            stats.put("belowConditionCount", belowCount);
            stats.put("equalConditionCount", equalCount);
            stats.put("smsEnabledCount", smsEnabledCount);
            stats.put("totalPhoneNumbers", totalPhoneNumbers);
            stats.put("totalSmsSent", totalSmsSent);
            stats.put("currencyPairDistribution", currencyPairCount);
            stats.put("equalConditionTolerance", "0.5%");
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);
            response.put("lastChecked", new java.util.Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fetch detailed alert statistics");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @PostMapping("/test-sms")
    public ResponseEntity<Map<String, Object>> testSms(@RequestBody Map<String, Object> request) {
        try {
            // Support both single and multiple phone numbers for testing
            List<String> phoneNumbers = new ArrayList<>();
            
            // Single phone number
            if (request.get("phoneNumber") != null) {
                String singlePhone = (String) request.get("phoneNumber");
                if (singlePhone != null && !singlePhone.trim().isEmpty()) {
                    phoneNumbers.add(singlePhone.trim());
                }
            }
            
            // Multiple phone numbers
            if (request.get("phoneNumbers") != null) {
                @SuppressWarnings("unchecked")
                List<String> multiplePhones = (List<String>) request.get("phoneNumbers");
                if (multiplePhones != null) {
                    for (String phone : multiplePhones) {
                        if (phone != null && !phone.trim().isEmpty() && !phoneNumbers.contains(phone.trim())) {
                            phoneNumbers.add(phone.trim());
                        }
                    }
                }
            }
            
            if (phoneNumbers.isEmpty()) {
                throw new IllegalArgumentException("Phone number is required");
            }
            
            // Validate all phone numbers
            List<String> invalidNumbers = new ArrayList<>();
            for (String phoneNumber : phoneNumbers) {
                if (!isValidPhoneNumber(phoneNumber)) {
                    invalidNumbers.add(phoneNumber);
                }
            }
            
            if (!invalidNumbers.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid phone number format(s): " + invalidNumbers);
                errorResponse.put("expectedFormat", "Country code + phone number (e.g., +1234567890)");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Send test SMS to all numbers
            int successCount = 0;
            int failCount = 0;
            List<Map<String, Object>> results = new ArrayList<>();
            
            for (String phoneNumber : phoneNumbers) {
                Map<String, Object> result = new HashMap<>();
                result.put("phoneNumber", maskPhoneNumber(phoneNumber));
                
                boolean smsSent = smsService.sendTestSms(phoneNumber);
                result.put("success", smsSent);
                result.put("message", smsSent ? "Test SMS sent successfully" : "Failed to send test SMS");
                
                results.add(result);
                
                if (smsSent) {
                    successCount++;
                } else {
                    failCount++;
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", successCount > 0);
            response.put("results", results);
            response.put("successCount", successCount);
            response.put("failCount", failCount);
            response.put("totalNumbers", phoneNumbers.size());
            response.put("twilioNumber", smsService.getTwilioPhoneNumber());
            response.put("timestamp", new java.util.Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", new java.util.Date());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/sms-status")
    public ResponseEntity<Map<String, Object>> getSmsStatus() {
        try {
            boolean isConfigured = smsService.isTwilioConfigured();
            boolean isConnected = smsService.testSmsConnection();
            boolean isEnabled = smsService.isSmsEnabled();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("smsEnabled", isEnabled);
            response.put("twilioConfigured", isConfigured);
            response.put("twilioConnected", isConnected);
            response.put("twilioAccountSid", smsService.getTwilioAccountSidPreview());
            response.put("twilioPhoneNumber", smsService.getTwilioPhoneNumber());
            response.put("message", isConnected ? 
                "SMS service is connected and ready" : 
                (isConfigured ? "SMS service configured but connection failed" : "SMS service not configured"));
            response.put("timestamp", new java.util.Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("smsEnabled", false);
            errorResponse.put("twilioConfigured", false);
            errorResponse.put("twilioConnected", false);
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", new java.util.Date());
            return ResponseEntity.internalServerError().body(errorResponse);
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