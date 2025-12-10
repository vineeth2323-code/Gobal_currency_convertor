package com.currencyconverter.controller;

import com.currencyconverter.entity.ConversionHistory;
import com.currencyconverter.entity.HistoricalRate;
import com.currencyconverter.repository.ConversionHistoryRepository;
import com.currencyconverter.repository.HistoricalRateRepository;
import com.currencyconverter.service.CurrencyService;
import com.currencyconverter.service.ForexApiService;
import com.currencyconverter.service.GrowthAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/currency")
@CrossOrigin(origins = "http://localhost:3000")
public class CurrencyController {
    
    private static final Logger logger = Logger.getLogger(CurrencyController.class.getName());
    
    @Autowired
    private CurrencyService currencyService;
    
    @Autowired
    private GrowthAnalysisService growthAnalysisService;
    
    @Autowired
    private HistoricalRateRepository historicalRateRepository;
    
    @Autowired
    private ConversionHistoryRepository conversionHistoryRepository;
    
    @Autowired
    private ForexApiService forexApiService;

    // =========================================================================
    // FOREX API ENDPOINTS
    // =========================================================================

    @GetMapping("/forex/test")
    public ResponseEntity<Map<String, Object>> testForexApi() {
        try {
            Map<String, Object> apiTest = forexApiService.testApiConnection();
            apiTest.put("timestamp", new Date());
            return ResponseEntity.ok(apiTest);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Forex API test failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/forex/rate/{fromCurrency}/{toCurrency}")
    public ResponseEntity<Map<String, Object>> getRealExchangeRate(
            @PathVariable String fromCurrency, 
            @PathVariable String toCurrency) {
        try {
            Double rate = forexApiService.getExchangeRate(fromCurrency, toCurrency);
            
            Map<String, Object> response = new HashMap<>();
            if (rate != null) {
                response.put("fromCurrency", fromCurrency);
                response.put("toCurrency", toCurrency);
                response.put("exchangeRate", rate);
                response.put("success", true);
                response.put("dataSource", "Real ExchangeRate-API");
                response.put("timestamp", new Date());
            } else {
                response.put("success", false);
                response.put("error", "Could not fetch real exchange rate");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Real rate fetch failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/forex/currencies")
    public ResponseEntity<Map<String, Object>> getRealSupportedCurrencies() {
        try {
            List<String> currencies = forexApiService.getSupportedCurrencies();
            
            Map<String, Object> response = new HashMap<>();
            response.put("currencies", currencies);
            response.put("count", currencies.size());
            response.put("success", true);
            response.put("dataSource", "Real ExchangeRate-API");
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Failed to fetch real currencies: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // =========================================================================
    // CORE CURRENCY CONVERSION ENDPOINTS
    // =========================================================================

    @PostMapping("/convert")
    public ResponseEntity<Map<String, Object>> convertCurrency(@Valid @RequestBody Map<String, Object> request) {
        try {
            logger.info("Conversion request received: " + request);
            
            String fromCurrency = (String) request.get("fromCurrency");
            String toCurrency = (String) request.get("toCurrency");
            Double amount = Double.parseDouble(request.get("amount").toString());
            
            // Validate currencies
            List<String> availableCurrencies = currencyService.getAvailableCurrencies();
            if (!availableCurrencies.contains(fromCurrency.toUpperCase()) || 
                !availableCurrencies.contains(toCurrency.toUpperCase())) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid currency code. Available currencies: " + availableCurrencies);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Double convertedAmount = currencyService.convertCurrency(fromCurrency, toCurrency, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("fromCurrency", fromCurrency);
            response.put("toCurrency", toCurrency);
            response.put("amount", amount);
            response.put("convertedAmount", convertedAmount);
            response.put("exchangeRate", convertedAmount / amount);
            response.put("success", true);
            response.put("timestamp", new Date());
            response.put("message", "Conversion successful and saved to database");
            
            logger.info("Conversion successful: " + response);
            
            return ResponseEntity.ok(response);
            
        } catch (NumberFormatException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Invalid amount format. Please enter a valid number.");
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            logger.severe("Conversion error: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/currencies")
    public ResponseEntity<Map<String, Object>> getAvailableCurrencies() {
        try {
            List<String> currencies = currencyService.getAvailableCurrencies();
            Map<String, Object> response = new HashMap<>();
            response.put("currencies", currencies);
            response.put("count", currencies.size());
            response.put("success", true);
            response.put("timestamp", new Date());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error fetching currencies: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve currencies");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getConversionHistory() {
        try {
            List<ConversionHistory> history = currencyService.getConversionHistory();
            Map<String, Object> response = new HashMap<>();
            response.put("history", history);
            response.put("count", history.size());
            response.put("success", true);
            response.put("timestamp", new Date());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error fetching history: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve conversion history");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/rates/{baseCurrency}")
    public ResponseEntity<Map<String, Object>> getExchangeRates(@PathVariable String baseCurrency) {
        try {
            // Validate base currency
            if (!currencyService.isCurrencySupported(baseCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid base currency: " + baseCurrency);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Double> rates = currencyService.getExchangeRates(baseCurrency);
            Map<String, Object> response = new HashMap<>();
            response.put("baseCurrency", baseCurrency.toUpperCase());
            response.put("rates", rates);
            response.put("count", rates.size());
            response.put("success", true);
            response.put("timestamp", new Date());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error fetching exchange rates: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve exchange rates");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/rate/{fromCurrency}/{toCurrency}")
    public ResponseEntity<Map<String, Object>> getExchangeRate(
            @PathVariable String fromCurrency, 
            @PathVariable String toCurrency) {
        try {
            // Validate currencies
            if (!currencyService.isCurrencySupported(fromCurrency) || !currencyService.isCurrencySupported(toCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid currency code(s)");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Double rate = currencyService.getDirectExchangeRate(fromCurrency, toCurrency);
            
            if (rate == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Exchange rate not available for " + fromCurrency + " to " + toCurrency);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("fromCurrency", fromCurrency.toUpperCase());
            response.put("toCurrency", toCurrency.toUpperCase());
            response.put("exchangeRate", rate);
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching exchange rate: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve exchange rate");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/validate/{currency}")
    public ResponseEntity<Map<String, Object>> validateCurrency(@PathVariable String currency) {
        try {
            boolean isValid = currencyService.isCurrencySupported(currency);
            List<String> allCurrencies = currencyService.getAvailableCurrencies();
            
            Map<String, Object> response = new HashMap<>();
            response.put("currency", currency.toUpperCase());
            response.put("isValid", isValid);
            response.put("availableCurrencies", allCurrencies);
            response.put("totalCurrencies", allCurrencies.size());
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error validating currency: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to validate currency");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    // =========================================================================
    // UPDATED RATES ENDPOINTS (FIXED)
    // =========================================================================

    @GetMapping("/all-rates")
    public ResponseEntity<Map<String, Object>> getAllRates() {
        try {
            // Use USD as default base currency
            Map<String, Double> allRates = currencyService.getAllExchangeRates("USD");
            
            Map<String, Object> response = new HashMap<>();
            response.put("rates", allRates);
            response.put("count", allRates.size());
            response.put("baseCurrency", "USD");
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching all rates: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve all rates");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/all-rates/{baseCurrency}")
    public ResponseEntity<Map<String, Object>> getAllRatesWithBase(@PathVariable String baseCurrency) {
        try {
            // Validate base currency
            if (!currencyService.isCurrencySupported(baseCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid base currency: " + baseCurrency);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Double> allRates = currencyService.getAllExchangeRates(baseCurrency);
            
            Map<String, Object> response = new HashMap<>();
            response.put("rates", allRates);
            response.put("count", allRates.size());
            response.put("baseCurrency", baseCurrency.toUpperCase());
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching all rates: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve all rates");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/supported-pairs")
    public ResponseEntity<Map<String, Object>> getSupportedPairs() {
        try {
            // Use USD as default base currency
            Map<String, Double> allRates = currencyService.getAllExchangeRates("USD");
            List<String> supportedPairs = new ArrayList<>(allRates.keySet());
            Collections.sort(supportedPairs);
            
            Map<String, Object> response = new HashMap<>();
            response.put("supportedPairs", supportedPairs);
            response.put("count", supportedPairs.size());
            response.put("baseCurrency", "USD");
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching supported pairs: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve supported pairs");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/supported-pairs/{baseCurrency}")
    public ResponseEntity<Map<String, Object>> getSupportedPairsWithBase(@PathVariable String baseCurrency) {
        try {
            // Validate base currency
            if (!currencyService.isCurrencySupported(baseCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid base currency: " + baseCurrency);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Double> allRates = currencyService.getAllExchangeRates(baseCurrency);
            List<String> supportedPairs = new ArrayList<>(allRates.keySet());
            Collections.sort(supportedPairs);
            
            Map<String, Object> response = new HashMap<>();
            response.put("supportedPairs", supportedPairs);
            response.put("count", supportedPairs.size());
            response.put("baseCurrency", baseCurrency.toUpperCase());
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching supported pairs: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve supported pairs");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            // Test database connection by fetching currencies
            List<String> currencies = currencyService.getAvailableCurrencies();
            Map<String, Double> rates = currencyService.getAllExchangeRates("USD");
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "UP");
            response.put("message", "Currency Converter API is running successfully!");
            response.put("database", "MySQL (XAMPP)");
            response.put("availableCurrencies", currencies.size());
            response.put("supportedPairs", rates.size());
            response.put("timestamp", new Date());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Health check failed: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "DOWN");
            errorResponse.put("message", "API is experiencing issues");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", new Date());
            errorResponse.put("success", false);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @DeleteMapping("/history/{id}")
    public ResponseEntity<Map<String, Object>> deleteHistoryEntry(@PathVariable Long id) {
        try {
            // Note: In a real application, you would implement this method in the service
            // For now, we'll return a message indicating the functionality
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delete functionality for history entry with ID: " + id);
            response.put("note", "This endpoint would delete the conversion history entry in a production environment");
            response.put("timestamp", new Date());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error deleting history entry: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to delete history entry");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        try {
            List<ConversionHistory> history = currencyService.getConversionHistory();
            List<String> currencies = currencyService.getAvailableCurrencies();
            Map<String, Double> allRates = currencyService.getAllExchangeRates("USD");
            
            // Calculate some basic statistics
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalConversions", history.size());
            stats.put("totalSupportedCurrencies", currencies.size());
            stats.put("totalExchangeRatePairs", allRates.size());
            stats.put("mostPopularFromCurrency", getMostPopularCurrency(history, true));
            stats.put("mostPopularToCurrency", getMostPopularCurrency(history, false));
            
            Map<String, Object> response = new HashMap<>();
            response.put("statistics", stats);
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching statistics: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve statistics");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Currency Converter API");
        info.put("version", "2.0.0");
        info.put("description", "Global currency conversion with MySQL persistence");
        info.put("features", Arrays.asList(
            "30+ supported currencies",
            "Real-time exchange rates",
            "Conversion history tracking",
            "MySQL database storage",
            "RESTful API endpoints",
            "CORS enabled for frontend",
            "Growth analysis and predictions"
        ));
        info.put("endpoints", Arrays.asList(
            "POST /api/currency/convert - Convert currencies",
            "GET /api/currency/currencies - Get all currencies",
            "GET /api/currency/history - Get conversion history",
            "GET /api/currency/rates/{base} - Get rates for base currency",
            "GET /api/currency/rate/{from}/{to} - Get specific rate",
            "GET /api/currency/growth/{from}/{to} - Growth analysis",
            "GET /api/currency/health - Health check"
        ));
        
        Map<String, Object> response = new HashMap<>();
        response.put("info", info);
        response.put("success", true);
        response.put("timestamp", new Date());
        
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // GROWTH ANALYSIS ENDPOINTS
    // =========================================================================

    @GetMapping("/growth/{fromCurrency}/{toCurrency}")
    public ResponseEntity<Map<String, Object>> getCurrencyGrowthAnalysis(
            @PathVariable String fromCurrency, 
            @PathVariable String toCurrency) {
        try {
            logger.info("Growth analysis request: " + fromCurrency + " to " + toCurrency);
            
            // Validate currencies
            if (!currencyService.isCurrencySupported(fromCurrency) || 
                !currencyService.isCurrencySupported(toCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid currency code(s)");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            if (fromCurrency.equalsIgnoreCase(toCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Cannot analyze same currency");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Object> analysis = growthAnalysisService.getCurrencyGrowthAnalysis(
                fromCurrency.toUpperCase(), toCurrency.toUpperCase());
            
            analysis.put("timestamp", new Date());
            
            if (analysis.get("success") != null && !(Boolean) analysis.get("success")) {
                return ResponseEntity.badRequest().body(analysis);
            }
            
            logger.info("Growth analysis completed successfully for " + fromCurrency + " to " + toCurrency);
            
            return ResponseEntity.ok(analysis);
            
        } catch (Exception e) {
            logger.severe("Error in growth analysis controller: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Server error during analysis: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/growth/test/{fromCurrency}/{toCurrency}")
    public ResponseEntity<Map<String, Object>> testGrowthEndpoint(
            @PathVariable String fromCurrency, 
            @PathVariable String toCurrency) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Growth analysis endpoint is working!");
            response.put("currencies", fromCurrency + " to " + toCurrency);
            response.put("timestamp", new Date());
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Test failed: " + e.getMessage());
            error.put("success", false);
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/growth/status")
    public ResponseEntity<Map<String, Object>> getGrowthServiceStatus() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("service", "Growth Analysis Service");
            response.put("status", "ACTIVE");
            response.put("description", "Provides historical analysis and future predictions");
            response.put("features", Arrays.asList(
                "Historical trend analysis",
                "Growth metrics calculation",
                "Volatility assessment",
                "Future trend predictions",
                "Interactive chart data"
            ));
            response.put("timestamp", new Date());
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Status check failed: " + e.getMessage());
            error.put("success", false);
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @PostMapping("/growth/compare")
    public ResponseEntity<Map<String, Object>> getComparativeAnalysis(
            @RequestBody Map<String, Object> request) {
        try {
            String baseCurrency = (String) request.get("baseCurrency");
            @SuppressWarnings("unchecked")
            List<String> targetCurrencies = (List<String>) request.get("targetCurrencies");
            
            if (baseCurrency == null || targetCurrencies == null || targetCurrencies.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Base currency and target currencies are required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Validate base currency
            if (!currencyService.isCurrencySupported(baseCurrency)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid base currency: " + baseCurrency);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Validate target currencies
            for (String targetCurrency : targetCurrencies) {
                if (!currencyService.isCurrencySupported(targetCurrency)) {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("success", false);
                    errorResponse.put("error", "Invalid target currency: " + targetCurrency);
                    return ResponseEntity.badRequest().body(errorResponse);
                }
            }
            
            Map<String, Object> analysis = growthAnalysisService.getComparativeAnalysis(
                baseCurrency.toUpperCase(), targetCurrencies);
            
            analysis.put("timestamp", new Date());
            return ResponseEntity.ok(analysis);
            
        } catch (Exception e) {
            logger.severe("Error in comparative analysis: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to perform comparative analysis");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/growth/available-pairs")
    public ResponseEntity<Map<String, Object>> getAvailableHistoricalPairs() {
        try {
            // Return major currency pairs that are commonly analyzed
            List<String> majorPairs = Arrays.asList(
                "USD_EUR", "USD_GBP", "USD_JPY", "USD_INR", "USD_CAD", 
                "USD_AUD", "USD_CHF", "USD_CNY", "USD_SGD", "USD_HKD",
                "EUR_GBP", "EUR_JPY", "EUR_CHF", "EUR_CAD", "EUR_AUD",
                "GBP_JPY", "GBP_CHF", "GBP_CAD", "GBP_AUD", "GBP_INR"
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("availablePairs", majorPairs);
            response.put("count", majorPairs.size());
            response.put("note", "Historical data is automatically generated for any currency pair on first request");
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching available pairs: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve available pairs");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/growth/supported-currencies")
    public ResponseEntity<Map<String, Object>> getGrowthSupportedCurrencies() {
        try {
            List<String> currencies = currencyService.getAvailableCurrencies();
            
            Map<String, Object> response = new HashMap<>();
            response.put("currencies", currencies);
            response.put("count", currencies.size());
            response.put("message", "Growth analysis available for all supported currency pairs");
            response.put("success", true);
            response.put("timestamp", new Date());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Error fetching growth supported currencies: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve supported currencies");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    // =========================================================================
    // DEBUG ENDPOINTS
    // =========================================================================

    @GetMapping("/growth/debug/database")
    public ResponseEntity<Map<String, Object>> debugDatabase() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            // Test database connection
            long historicalCount = historicalRateRepository.count();
            long conversionCount = conversionHistoryRepository.count();
            
            response.put("historicalRecordsCount", historicalCount);
            response.put("conversionHistoryCount", conversionCount);
            response.put("databaseStatus", "CONNECTED");
            response.put("success", true);
            response.put("timestamp", new Date());
            
            logger.info("Database debug - Historical records: " + historicalCount + ", Conversion records: " + conversionCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Database debug failed: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("databaseStatus", "ERROR");
            error.put("error", e.getMessage());
            error.put("success", false);
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/growth/debug/create-test-data")
    public ResponseEntity<Map<String, Object>> createTestData() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            // Manually create some test data
            LocalDate date = LocalDate.now();
            HistoricalRate testRecord = new HistoricalRate("USD", "EUR", 0.93, date);
            historicalRateRepository.save(testRecord);
            
            long count = historicalRateRepository.count();
            
            response.put("message", "Test data created successfully");
            response.put("record", "USD to EUR = 0.93 on " + date);
            response.put("totalRecords", count);
            response.put("success", true);
            
            logger.info("Test data created. Total records: " + count);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Failed to create test data: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to create test data: " + e.getMessage());
            error.put("success", false);
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/growth/debug/clear-data")
    public ResponseEntity<Map<String, Object>> clearTestData() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            long countBefore = historicalRateRepository.count();
            historicalRateRepository.deleteAll();
            long countAfter = historicalRateRepository.count();
            
            response.put("message", "Test data cleared successfully");
            response.put("recordsBefore", countBefore);
            response.put("recordsAfter", countAfter);
            response.put("success", true);
            
            logger.info("Test data cleared. Before: " + countBefore + ", After: " + countAfter);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Failed to clear test data: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to clear test data: " + e.getMessage());
            error.put("success", false);
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // Helper method to find most popular currency
    private String getMostPopularCurrency(List<ConversionHistory> history, boolean isFromCurrency) {
        if (history.isEmpty()) {
            return "N/A";
        }
        
        Map<String, Integer> frequency = new HashMap<>();
        for (ConversionHistory record : history) {
            String currency = isFromCurrency ? record.getFromCurrency() : record.getToCurrency();
            frequency.put(currency, frequency.getOrDefault(currency, 0) + 1);
        }
        
        return frequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }
}