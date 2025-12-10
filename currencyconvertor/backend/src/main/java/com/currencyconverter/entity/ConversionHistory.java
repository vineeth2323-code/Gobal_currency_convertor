package com.currencyconverter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversion_history")
public class ConversionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "From currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Column(name = "from_currency", nullable = false, length = 3)
    private String fromCurrency;
    
    @NotBlank(message = "To currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Column(name = "to_currency", nullable = false, length = 3)
    private String toCurrency;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Column(nullable = false)
    private Double amount;
    
    @NotNull
    @Column(name = "converted_amount", nullable = false)
    private Double convertedAmount;
    
    @NotNull
    @Positive
    @Column(name = "exchange_rate", nullable = false)
    private Double exchangeRate;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    public ConversionHistory() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ConversionHistory(String fromCurrency, String toCurrency, Double amount, 
                           Double convertedAmount, Double exchangeRate) {
        this();
        this.fromCurrency = fromCurrency.toUpperCase();
        this.toCurrency = toCurrency.toUpperCase();
        this.amount = amount;
        this.convertedAmount = convertedAmount;
        this.exchangeRate = exchangeRate;
    }
    
    // PrePersist to ensure timestamp is set
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFromCurrency() { return fromCurrency; }
    public void setFromCurrency(String fromCurrency) { 
        this.fromCurrency = fromCurrency != null ? fromCurrency.toUpperCase() : null; 
    }
    
    public String getToCurrency() { return toCurrency; }
    public void setToCurrency(String toCurrency) { 
        this.toCurrency = toCurrency != null ? toCurrency.toUpperCase() : null; 
    }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public Double getConvertedAmount() { return convertedAmount; }
    public void setConvertedAmount(Double convertedAmount) { this.convertedAmount = convertedAmount; }
    
    public Double getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(Double exchangeRate) { this.exchangeRate = exchangeRate; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return "ConversionHistory{" +
                "id=" + id +
                ", fromCurrency='" + fromCurrency + '\'' +
                ", toCurrency='" + toCurrency + '\'' +
                ", amount=" + amount +
                ", convertedAmount=" + convertedAmount +
                ", exchangeRate=" + exchangeRate +
                ", timestamp=" + timestamp +
                '}';
    }
}