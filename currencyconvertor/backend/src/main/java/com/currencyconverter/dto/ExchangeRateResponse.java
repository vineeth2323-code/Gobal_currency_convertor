package com.currencyconverter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class ExchangeRateResponse {
    private String base;
    private String date;
    private Map<String, Double> rates;
    private boolean success;
    private String error;

    // Constructors
    public ExchangeRateResponse() {}

    public ExchangeRateResponse(String base, String date, Map<String, Double> rates) {
        this.base = base;
        this.date = date;
        this.rates = rates;
        this.success = true;
    }

    public ExchangeRateResponse(String error) {
        this.error = error;
        this.success = false;
    }

    // Getters and Setters
    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Map<String, Double> getRates() { return rates; }
    public void setRates(Map<String, Double> rates) { this.rates = rates; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}