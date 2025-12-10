package com.currencyconverter.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "currency_alerts")
public class CurrencyAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private String fromCurrency;
    
    @Column(nullable = false)
    private String toCurrency;
    
    @Column(nullable = false)
    private Double targetRate;
    
    @Column(nullable = false)
    private String conditionType; // "ABOVE", "BELOW", "EQUAL"
    
    @Column(nullable = false)
    private Boolean isActive;
    
    @Column(nullable = false)
    private Boolean isTriggered;
    
    @Column(name = "triggered_count", nullable = false)
    private Integer triggeredCount;
    
    private LocalDateTime triggeredAt;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;
    
    @Column(columnDefinition = "TEXT")
    private String notificationMessage;
    
    // NEW: Support for multiple phone numbers
    @ElementCollection
    @CollectionTable(name = "alert_phone_numbers", joinColumns = @JoinColumn(name = "alert_id"))
    @Column(name = "phone_number")
    private List<String> phoneNumbers = new ArrayList<>();
    
    // NEW: SMS settings for this alert
    @Column(name = "sms_enabled")
    private Boolean smsEnabled = true;
    
    @Column(name = "sms_sent_count")
    private Integer smsSentCount = 0;
    
    // Constructors
    public CurrencyAlert() {
        this.isActive = true;
        this.isTriggered = false;
        this.triggeredCount = 0;
        this.createdAt = LocalDateTime.now();
        this.lastCheckedAt = LocalDateTime.now();
        this.smsSentCount = 0;
    }
    
    public CurrencyAlert(String userId, String fromCurrency, String toCurrency, 
                        Double targetRate, String conditionType) {
        this();
        this.userId = userId;
        this.fromCurrency = fromCurrency.toUpperCase();
        this.toCurrency = toCurrency.toUpperCase();
        this.targetRate = targetRate;
        this.conditionType = conditionType.toUpperCase();
    }
    
    // NEW: Constructor with phone numbers list
    public CurrencyAlert(String userId, String fromCurrency, String toCurrency, 
                        Double targetRate, String conditionType, List<String> phoneNumbers) {
        this(userId, fromCurrency, toCurrency, targetRate, conditionType);
        if (phoneNumbers != null) {
            this.phoneNumbers = new ArrayList<>(phoneNumbers);
        }
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getFromCurrency() { return fromCurrency; }
    public void setFromCurrency(String fromCurrency) { this.fromCurrency = fromCurrency; }
    
    public String getToCurrency() { return toCurrency; }
    public void setToCurrency(String toCurrency) { this.toCurrency = toCurrency; }
    
    public Double getTargetRate() { return targetRate; }
    public void setTargetRate(Double targetRate) { this.targetRate = targetRate; }
    
    public String getConditionType() { return conditionType; }
    public void setConditionType(String conditionType) { this.conditionType = conditionType; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public Boolean getIsTriggered() { return isTriggered; }
    public void setIsTriggered(Boolean isTriggered) { this.isTriggered = isTriggered; }
    
    public Integer getTriggeredCount() { return triggeredCount; }
    public void setTriggeredCount(Integer triggeredCount) { this.triggeredCount = triggeredCount; }
    
    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getLastCheckedAt() { return lastCheckedAt; }
    public void setLastCheckedAt(LocalDateTime lastCheckedAt) { this.lastCheckedAt = lastCheckedAt; }
    
    public String getNotificationMessage() { return notificationMessage; }
    public void setNotificationMessage(String notificationMessage) { this.notificationMessage = notificationMessage; }
    
    // NEW: Phone numbers getters and setters
    public List<String> getPhoneNumbers() { return phoneNumbers; }
    public void setPhoneNumbers(List<String> phoneNumbers) { 
        this.phoneNumbers = phoneNumbers != null ? new ArrayList<>(phoneNumbers) : new ArrayList<>();
    }
    
    // Helper methods for phone numbers
    public void addPhoneNumber(String phoneNumber) {
        if (phoneNumber != null && !phoneNumber.trim().isEmpty() && !this.phoneNumbers.contains(phoneNumber.trim())) {
            this.phoneNumbers.add(phoneNumber.trim());
        }
    }
    
    public void removePhoneNumber(String phoneNumber) {
        this.phoneNumbers.remove(phoneNumber);
    }
    
    public void clearPhoneNumbers() {
        this.phoneNumbers.clear();
    }
    
    public Boolean getSmsEnabled() { return smsEnabled; }
    public void setSmsEnabled(Boolean smsEnabled) { this.smsEnabled = smsEnabled; }
    
    public Integer getSmsSentCount() { return smsSentCount; }
    public void setSmsSentCount(Integer smsSentCount) { this.smsSentCount = smsSentCount; }
    
    public void incrementSmsSentCount() {
        this.smsSentCount = (this.smsSentCount == null ? 0 : this.smsSentCount) + 1;
    }
    
    @Override
    public String toString() {
        return "CurrencyAlert{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", fromCurrency='" + fromCurrency + '\'' +
                ", toCurrency='" + toCurrency + '\'' +
                ", targetRate=" + targetRate +
                ", conditionType='" + conditionType + '\'' +
                ", isActive=" + isActive +
                ", isTriggered=" + isTriggered +
                ", triggeredCount=" + triggeredCount +
                ", triggeredAt=" + triggeredAt +
                ", createdAt=" + createdAt +
                ", lastCheckedAt=" + lastCheckedAt +
                ", phoneNumbers=" + phoneNumbers +
                ", smsEnabled=" + smsEnabled +
                ", smsSentCount=" + smsSentCount +
                '}';
    }
}