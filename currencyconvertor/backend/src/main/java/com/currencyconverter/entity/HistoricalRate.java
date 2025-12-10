package com.currencyconverter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "historical_rates")
public class HistoricalRate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 3, max = 3)
    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;
    
    @NotBlank
    @Size(min = 3, max = 3)
    @Column(name = "target_currency", nullable = false, length = 3)
    private String targetCurrency;
    
    @NotNull
    @Positive
    @Column(name = "exchange_rate", nullable = false)
    private Double exchangeRate;
    
    @NotNull
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(name = "yearly_growth")
    private Double yearlyGrowth;
    
    @Column(name = "five_year_growth")
    private Double fiveYearGrowth;

    public HistoricalRate() {}

    public HistoricalRate(String baseCurrency, String targetCurrency, 
                         Double exchangeRate, LocalDate date) {
        this.baseCurrency = baseCurrency.toUpperCase();
        this.targetCurrency = targetCurrency.toUpperCase();
        this.exchangeRate = exchangeRate;
        this.date = date;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { 
        this.baseCurrency = baseCurrency != null ? baseCurrency.toUpperCase() : null; 
    }
    
    public String getTargetCurrency() { return targetCurrency; }
    public void setTargetCurrency(String targetCurrency) { 
        this.targetCurrency = targetCurrency != null ? targetCurrency.toUpperCase() : null; 
    }
    
    public Double getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(Double exchangeRate) { this.exchangeRate = exchangeRate; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public Double getYearlyGrowth() { return yearlyGrowth; }
    public void setYearlyGrowth(Double yearlyGrowth) { this.yearlyGrowth = yearlyGrowth; }
    
    public Double getFiveYearGrowth() { return fiveYearGrowth; }
    public void setFiveYearGrowth(Double fiveYearGrowth) { this.fiveYearGrowth = fiveYearGrowth; }

    @Override
    public String toString() {
        return "HistoricalRate{" +
                "id=" + id +
                ", baseCurrency='" + baseCurrency + '\'' +
                ", targetCurrency='" + targetCurrency + '\'' +
                ", exchangeRate=" + exchangeRate +
                ", date=" + date +
                ", yearlyGrowth=" + yearlyGrowth +
                ", fiveYearGrowth=" + fiveYearGrowth +
                '}';
    }
}