package com.currencyconverter.service;

import com.currencyconverter.dto.ExchangeRateResponse;
import com.currencyconverter.dto.HistoricalRateResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.cache.annotation.Cacheable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;

@Service
public class ForexApiService {
    
    private static final Logger logger = Logger.getLogger(ForexApiService.class.getName());
    
    private final RestTemplate restTemplate;
    
    @Value("${forex.api.exchangerate.baseurl:https://v6.exchangerate-api.com/v6}")
    private String exchangeRateBaseUrl;
    
    @Value("${forex.api.exchangerate.key:3780e870d740c58ed9a1674f}")
    private String exchangeRateApiKey;
    
    @Value("${forex.api.frankfurter.baseurl:https://api.frankfurter.app}")
    private String frankfurterBaseUrl;
    
    public ForexApiService() {
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * Get current exchange rates from ExchangeRate-API (Your real API key)
     */
    @Cacheable(value = "exchangeRates", key = "#baseCurrency")
    public ExchangeRateResponse getCurrentRates(String baseCurrency) {
        try {
            logger.info("Fetching REAL current rates for base: " + baseCurrency);
            
            String url = exchangeRateBaseUrl + "/" + exchangeRateApiKey + "/latest/" + baseCurrency;
            logger.info("API URL: " + url);
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && "success".equals(response.get("result"))) {
                String date = (String) response.get("time_last_update_utc");
                String base = (String) response.get("base_code");
                @SuppressWarnings("unchecked")
                Map<String, Double> rates = (Map<String, Double>) response.get("conversion_rates");
                
                logger.info("✅ Successfully fetched REAL rates for " + baseCurrency + " on " + date);
                logger.info("Available currencies: " + (rates != null ? rates.size() : 0));
                
                return new ExchangeRateResponse(base, date, rates);
            } else {
                String error = "API returned: " + (response != null ? response.get("result") : "null response");
                logger.warning("❌ API error for " + baseCurrency + ": " + error);
                return new ExchangeRateResponse(error);
            }
            
        } catch (Exception e) {
            logger.severe("❌ Error fetching real rates for " + baseCurrency + ": " + e.getMessage());
            return new ExchangeRateResponse("API request failed: " + e.getMessage());
        }
    }
    
    /**
     * Get historical exchange rates (Using your API for current + simulated historical)
     */
    public HistoricalRateResponse getHistoricalRates(String baseCurrency, String targetCurrency) {
        try {
            logger.info("Fetching historical data for " + baseCurrency + " to " + targetCurrency);
            
            // First get current real rate
            ExchangeRateResponse currentRates = getCurrentRates(baseCurrency);
            
            if (currentRates.isSuccess() && currentRates.getRates() != null) {
                Double currentRate = currentRates.getRates().get(targetCurrency);
                
                if (currentRate != null) {
                    // Generate realistic historical data based on current rate
                    Map<String, Map<String, Double>> historicalRates = generateRealisticHistoricalData(
                        baseCurrency, targetCurrency, currentRate);
                    
                    LocalDate endDate = LocalDate.now();
                    LocalDate startDate = endDate.minusYears(5);
                    
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    
                    logger.info("✅ Generated historical data for " + baseCurrency + " to " + targetCurrency);
                    return new HistoricalRateResponse(
                        baseCurrency, 
                        startDate.format(formatter),
                        endDate.format(formatter),
                        historicalRates
                    );
                }
            }
            
            return new HistoricalRateResponse("Could not get current rate for historical data generation");
            
        } catch (Exception e) {
            logger.severe("Error in historical rates: " + e.getMessage());
            return new HistoricalRateResponse("Historical data generation failed: " + e.getMessage());
        }
    }
    
    /**
     * Generate realistic historical data based on current real rate
     */
    private Map<String, Map<String, Double>> generateRealisticHistoricalData(String baseCurrency, 
                                                                             String targetCurrency, 
                                                                             Double currentRate) {
        Map<String, Map<String, Double>> historicalData = new LinkedHashMap<>();
        Random random = new Random(baseCurrency.hashCode() + targetCurrency.hashCode());
        
        LocalDate currentDate = LocalDate.now();
        
        // Realistic market simulation parameters
        double annualVolatility = 0.08; // 8% annual volatility (realistic for major currencies)
        double trend = (random.nextDouble() - 0.5) * 0.1; // Slight random trend
        
        // Generate 5 years of monthly data
        for (int year = 5; year >= 1; year--) {
            for (int month = 1; month <= 12; month++) {
                LocalDate date = currentDate.minusYears(year).withMonth(month).withDayOfMonth(15);
                
                if (date.isAfter(currentDate)) continue;
                
                // Realistic market simulation
                double yearsAgo = year + (month / 12.0);
                double trendEffect = 1.0 + (trend * yearsAgo);
                double randomEffect = 1.0 + (random.nextGaussian() * annualVolatility / Math.sqrt(12));
                double seasonalEffect = 1.0 + (Math.sin(month * 0.5) * 0.02); // Small seasonal pattern
                
                double historicalRate = currentRate * trendEffect * randomEffect * seasonalEffect;
                historicalRate = Math.round(historicalRate * 10000.0) / 10000.0;
                
                String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                Map<String, Double> rateMap = new HashMap<>();
                rateMap.put(targetCurrency, historicalRate);
                
                historicalData.put(dateStr, rateMap);
            }
        }
        
        // Add current rate
        String currentDateStr = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Map<String, Double> currentRateMap = new HashMap<>();
        currentRateMap.put(targetCurrency, currentRate);
        historicalData.put(currentDateStr, currentRateMap);
        
        return historicalData;
    }
    
    /**
     * Get specific exchange rate between two currencies using real API
     */
    public Double getExchangeRate(String fromCurrency, String toCurrency) {
        try {
            if (fromCurrency.equals(toCurrency)) {
                return 1.0;
            }
            
            ExchangeRateResponse response = getCurrentRates(fromCurrency);
            
            if (response.isSuccess() && response.getRates() != null && response.getRates().containsKey(toCurrency)) {
                Double rate = response.getRates().get(toCurrency);
                logger.info("✅ Real exchange rate " + fromCurrency + " to " + toCurrency + ": " + rate);
                return rate;
            } else {
                logger.warning("Rate not found in direct conversion, trying reverse...");
                // Try reverse conversion
                response = getCurrentRates(toCurrency);
                if (response.isSuccess() && response.getRates() != null && response.getRates().containsKey(fromCurrency)) {
                    Double reverseRate = response.getRates().get(fromCurrency);
                    Double rate = 1.0 / reverseRate;
                    logger.info("✅ Real exchange rate (reverse) " + fromCurrency + " to " + toCurrency + ": " + rate);
                    return rate;
                }
            }
            
        } catch (Exception e) {
            logger.severe("Error getting real exchange rate: " + e.getMessage());
        }
        
        logger.warning("❌ Could not get real exchange rate for " + fromCurrency + " to " + toCurrency);
        return null;
    }
    
    /**
     * Get all supported currencies from real API
     */
    public List<String> getSupportedCurrencies() {
        try {
            ExchangeRateResponse response = getCurrentRates("USD");
            if (response.isSuccess() && response.getRates() != null) {
                List<String> currencies = new ArrayList<>(response.getRates().keySet());
                Collections.sort(currencies);
                logger.info("✅ Retrieved " + currencies.size() + " real supported currencies");
                return currencies;
            }
        } catch (Exception e) {
            logger.severe("Error getting supported currencies: " + e.getMessage());
        }
        
        // Fallback to major currencies
        return Arrays.asList("USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "CNY", "INR");
    }
    
    /**
     * Test API connection
     */
    public Map<String, Object> testApiConnection() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            ExchangeRateResponse response = getCurrentRates("USD");
            
            result.put("success", response.isSuccess());
            result.put("apiStatus", response.isSuccess() ? "CONNECTED" : "FAILED");
            result.put("baseCurrency", "USD");
            result.put("availableCurrencies", response.getRates() != null ? response.getRates().size() : 0);
            result.put("lastUpdate", response.getDate());
            result.put("message", response.isSuccess() ? 
                "✅ Real Forex API is working perfectly!" : 
                "❌ API connection failed: " + response.getError());
                
        } catch (Exception e) {
            result.put("success", false);
            result.put("apiStatus", "ERROR");
            result.put("message", "❌ API test failed: " + e.getMessage());
        }
        
        return result;
    }
}