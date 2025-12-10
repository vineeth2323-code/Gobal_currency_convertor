package com.currencyconverter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class HistoricalRateResponse {
    private String base;
    private String startDate;
    private String endDate;
    private Map<String, Map<String, Double>> rates;
    private boolean success;
    private String error;

    // Constructors
    public HistoricalRateResponse() {}

    public HistoricalRateResponse(String base, String startDate, String endDate, 
                                 Map<String, Map<String, Double>> rates) {
        this.base = base;
        this.startDate = startDate;
        this.endDate = endDate;
        this.rates = rates;
        this.success = true;
    }

    public HistoricalRateResponse(String error) {
        this.error = error;
        this.success = false;
    }

    // Getters and Setters
    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public Map<String, Map<String, Double>> getRates() { return rates; }
    public void setRates(Map<String, Map<String, Double>> rates) { this.rates = rates; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}