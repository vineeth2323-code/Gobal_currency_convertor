package com.currencyconverter.repository;

import com.currencyconverter.entity.CurrencyAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurrencyAlertRepository extends JpaRepository<CurrencyAlert, Long> {
    
    List<CurrencyAlert> findByUserIdAndIsActiveTrue(String userId);
    
    List<CurrencyAlert> findByUserId(String userId);
    
    List<CurrencyAlert> findByIsActiveTrueAndIsTriggeredFalse();
    
    @Query("SELECT a FROM CurrencyAlert a WHERE a.isActive = true AND a.isTriggered = false AND a.fromCurrency = :fromCurrency AND a.toCurrency = :toCurrency")
    List<CurrencyAlert> findActiveAlertsForCurrencyPair(@Param("fromCurrency") String fromCurrency, 
                                                       @Param("toCurrency") String toCurrency);
    
    long countByUserIdAndIsActiveTrue(String userId);
    
    // FIXED: Added missing method implementation
    long countByUserId(String userId);
    
    // NEW: Find alerts that are triggered
    List<CurrencyAlert> findByIsTriggeredTrue();
    
    // NEW: Find active alerts for a specific currency pair
    @Query("SELECT a FROM CurrencyAlert a WHERE a.isActive = true AND a.fromCurrency = :fromCurrency AND a.toCurrency = :toCurrency")
    List<CurrencyAlert> findByFromCurrencyAndToCurrencyAndIsActiveTrue(@Param("fromCurrency") String fromCurrency, 
                                                                      @Param("toCurrency") String toCurrency);
}