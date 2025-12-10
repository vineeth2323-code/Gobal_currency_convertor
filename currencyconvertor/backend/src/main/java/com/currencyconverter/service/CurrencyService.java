package com.currencyconverter.service;

import com.currencyconverter.entity.ConversionHistory;
import com.currencyconverter.entity.HistoricalRate;
import com.currencyconverter.repository.ConversionHistoryRepository;
import com.currencyconverter.repository.HistoricalRateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@Service
@Transactional
public class CurrencyService {
    
    private static final Logger logger = Logger.getLogger(CurrencyService.class.getName());
    
    @Autowired
    private ConversionHistoryRepository historyRepository;
    
    @Autowired
    private HistoricalRateRepository historicalRateRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${exchange.api.key:3780e870d740c58ed9a1674f}")
    private String apiKey;
    
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/";
    private static final long CACHE_DURATION_MINUTES = 30;
    
    // Cache for storing exchange rates
    private final Map<String, CachedRates> ratesCache = new HashMap<>();
    
    private static class CachedRates {
        Map<String, Double> rates;
        long timestamp;
        
        CachedRates(Map<String, Double> rates) {
            this.rates = rates;
            this.timestamp = System.currentTimeMillis();
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > TimeUnit.MINUTES.toMillis(CACHE_DURATION_MINUTES);
        }
    }
 

 public Double convertCurrency(String from, String to, Double amount) {
        try {
            // Validate input
            if (from == null || to == null || amount == null) {
                throw new IllegalArgumentException("From currency, to currency, and amount cannot be null");
            }
            
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0");
            }
            
            from = from.toUpperCase();
            to = to.toUpperCase();
            
            // Same currency conversion
            if (from.equals(to)) {
                ConversionHistory history = new ConversionHistory(from, to, amount, amount, 1.0);
                historyRepository.save(history);
                return amount;
            }
            
            // Get exchange rate from API
            Double rate = getExchangeRate(from, to);
            
            if (rate == null) {
                throw new RuntimeException("Exchange rate not available for " + from + " to " + to);
            }
            
            Double convertedAmount = Math.round(amount * rate * 100.0) / 100.0;
            
            // Save to database
            ConversionHistory history = new ConversionHistory(from, to, amount, convertedAmount, rate);
            historyRepository.save(history);
            
            logger.info("Conversion saved: " + from + " to " + to + " - Amount: " + amount + " - Rate: " + rate);
            
            return convertedAmount;
            
        } catch (Exception e) {
            logger.severe("Error converting currency: " + e.getMessage());
            throw new RuntimeException("Currency conversion failed: " + e.getMessage());
        }
    }
    
    private Double getExchangeRate(String from, String to) {
        try {
            // Try to get rate from cache first
            Map<String, Double> rates = getRatesFromCache(from);
            
            if (rates != null && rates.containsKey(to)) {
                return rates.get(to);
            }
            
            // If not in cache, fetch from API
            rates = fetchExchangeRatesFromAPI(from);
            if (rates != null && rates.containsKey(to)) {
                return rates.get(to);
            }
            
            logger.warning("Exchange rate not found for pair: " + from + " to " + to);
            return null;
            
        } catch (Exception e) {
            logger.severe("Error getting exchange rate: " + e.getMessage());
            return null;
        }
    }
    
    private Map<String, Double> getRatesFromCache(String baseCurrency) {
        CachedRates cached = ratesCache.get(baseCurrency);
        if (cached != null && !cached.isExpired()) {
            return cached.rates;
        }
        return null;
    }
    
    private Map<String, Double> fetchExchangeRatesFromAPI(String baseCurrency) {
        try {
            String url = BASE_URL + apiKey + "/latest/" + baseCurrency;
            
            logger.info("Fetching exchange rates from API for base currency: " + baseCurrency);
            
            ApiResponse response = restTemplate.getForObject(url, ApiResponse.class);
            
            if (response != null && "success".equals(response.result)) {
                Map<String, Double> rates = response.conversion_rates;
                
                // Cache the rates
                ratesCache.put(baseCurrency, new CachedRates(rates));
                
                logger.info("Successfully fetched rates for " + baseCurrency + ". Rates count: " + rates.size());
                return rates;
            } else {
                logger.warning("API response indicates failure for base currency: " + baseCurrency);
                if (response != null) {
                    logger.warning("API error: " + response.error_type);
                }
            }
            
        } catch (Exception e) {
            logger.severe("Error fetching exchange rates from API: " + e.getMessage());
        }
        
        return null;
    }
    
    public List<ConversionHistory> getConversionHistory() {
        try {
            return historyRepository.findAllByOrderByTimestampDesc();
        } catch (Exception e) {
            logger.severe("Error retrieving conversion history: " + e.getMessage());
            throw new RuntimeException("Failed to retrieve conversion history");
        }
    }
    
    public List<String> getAvailableCurrencies() {
        // Currencies supported by ExchangeRate-API
        return Arrays.asList(
            "USD", "EUR", "GBP", "JPY", "INR", "CAD", "AUD", "CHF", "CNY", 
            "SGD", "HKD", "KRW", "BRL", "MXN", "RUB", "ZAR", "AED", "TRY", 
            "SEK", "NZD", "NOK", "DKK", "PLN", "THB", "MYR", "IDR", "PHP", 
            "VND", "SAR", "QAR", "CZK", "HUF", "ILS", "ISK", "RON", "HKD"
        );
    }
    
    public Map<String, Double> getExchangeRates(String baseCurrency) {
        try {
            baseCurrency = baseCurrency.toUpperCase();
            Map<String, Double> rates = getRatesFromCache(baseCurrency);
            
            if (rates == null) {
                rates = fetchExchangeRatesFromAPI(baseCurrency);
            }
            
            if (rates == null) {
                throw new RuntimeException("Unable to fetch exchange rates for " + baseCurrency);
            }
            
            return rates;
            
        } catch (Exception e) {
            logger.severe("Error getting exchange rates: " + e.getMessage());
            throw new RuntimeException("Failed to retrieve exchange rates");
        }
    }
    
    /**
     * Get direct exchange rate between two currencies
     */
    public Double getDirectExchangeRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return 1.0;
        }
        
        return getExchangeRate(fromCurrency, toCurrency);
    }
    
    /**
     * Get all available currency pairs with rates (for a specific base currency)
     */
    public Map<String, Double> getAllExchangeRates(String baseCurrency) {
        return getExchangeRates(baseCurrency);
    }
    
    /**
     * Validate if currency is supported
     */
    public boolean isCurrencySupported(String currency) {
        return getAvailableCurrencies().contains(currency.toUpperCase());
    }
    
    /**
     * Preload cache for common base currencies
     */
    @Scheduled(fixedRate = 30 * 60 * 1000) // Every 30 minutes
    public void preloadCommonRates() {
        logger.info("Preloading common exchange rates...");
        
        String[] commonCurrencies = {"USD", "EUR", "GBP", "JPY", "INR"};
        
        for (String currency : commonCurrencies) {
            try {
                fetchExchangeRatesFromAPI(currency);
                // Small delay to avoid hitting API rate limits
                Thread.sleep(1000);
            } catch (Exception e) {
                logger.warning("Failed to preload rates for " + currency + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Clear expired cache entries
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // Every 5 minutes
    public void clearExpiredCache() {
        int initialSize = ratesCache.size();
        Iterator<Map.Entry<String, CachedRates>> iterator = ratesCache.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, CachedRates> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                iterator.remove();
            }
        }
        logger.info("Cleared expired cache entries. Before: " + initialSize + ", After: " + ratesCache.size());
    }
    
    // API Response inner class
    public static class ApiResponse {
        public String result;
        public String documentation;
        public String terms_of_use;
        public long time_last_update_unix;
        public String time_last_update_utc;
        public long time_next_update_unix;
        public String time_next_update_utc;
        public String base_code;
        public Map<String, Double> conversion_rates;
        public String error_type;
    }
}