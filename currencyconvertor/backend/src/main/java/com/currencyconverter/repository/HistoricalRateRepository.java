package com.currencyconverter.repository;

import com.currencyconverter.entity.HistoricalRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HistoricalRateRepository extends JpaRepository<HistoricalRate, Long> {
    
    List<HistoricalRate> findByBaseCurrencyAndTargetCurrencyOrderByDateDesc(
        String baseCurrency, String targetCurrency);
    
    List<HistoricalRate> findByBaseCurrencyAndTargetCurrencyAndDateBetweenOrderByDateAsc(
        String baseCurrency, String targetCurrency, LocalDate startDate, LocalDate endDate);
    
    Optional<HistoricalRate> findTopByBaseCurrencyAndTargetCurrencyOrderByDateDesc(
        String baseCurrency, String targetCurrency);
    
    @Query("SELECT DISTINCT hr.date FROM HistoricalRate hr WHERE hr.baseCurrency = :baseCurrency AND hr.targetCurrency = :targetCurrency ORDER BY hr.date DESC")
    List<LocalDate> findAvailableDates(@Param("baseCurrency") String baseCurrency, 
                                     @Param("targetCurrency") String targetCurrency);
    
    @Query("SELECT hr FROM HistoricalRate hr WHERE hr.baseCurrency = :baseCurrency AND hr.targetCurrency = :targetCurrency AND YEAR(hr.date) = :year ORDER BY hr.date ASC")
    List<HistoricalRate> findByBaseCurrencyAndTargetCurrencyAndYear(
        @Param("baseCurrency") String baseCurrency, 
        @Param("targetCurrency") String targetCurrency, 
        @Param("year") int year);
    
    boolean existsByBaseCurrencyAndTargetCurrency(String baseCurrency, String targetCurrency);
    
    @Query("SELECT COUNT(hr) FROM HistoricalRate hr WHERE hr.baseCurrency = :baseCurrency AND hr.targetCurrency = :targetCurrency")
    long countByBaseCurrencyAndTargetCurrency(@Param("baseCurrency") String baseCurrency, 
                                            @Param("targetCurrency") String targetCurrency);
}