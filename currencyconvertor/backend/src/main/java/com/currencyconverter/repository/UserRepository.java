package com.currencyconverter.repository;

import com.currencyconverter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUserId(String userId);
    
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByNotificationEnabledTrue();
    
    @Query("SELECT u FROM User u WHERE u.notificationEnabled = true AND u.isPhoneVerified = true")
    List<User> findUsersWithVerifiedPhoneAndNotifications();
    
    boolean existsByUserId(String userId);
    
    boolean existsByPhoneNumber(String phoneNumber);
    
    boolean existsByEmail(String email);
}