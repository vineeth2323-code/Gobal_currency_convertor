package com.currencyconverter.service;

import com.currencyconverter.entity.User;
import com.currencyconverter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@Transactional
public class UserService {

    private static final Logger logger = Logger.getLogger(UserService.class.getName());
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * Register a new user
     */
    public User registerUser(String userId, String name, String email, String phoneNumber) {
        try {
            // Check if user already exists
            if (userRepository.existsByUserId(userId)) {
                throw new IllegalArgumentException("User ID already exists: " + userId);
            }
            
            // Check if phone number already registered
            if (phoneNumber != null && userRepository.existsByPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("Phone number already registered: " + phoneNumber);
            }
            
            // Check if email already registered
            if (email != null && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already registered: " + email);
            }
            
            User user = new User(userId, name, email, phoneNumber);
            User savedUser = userRepository.save(user);
            
            logger.info("✅ User registered successfully: " + userId);
            
            // Send welcome SMS if phone number provided
            if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
                try {
                    String welcomeMessage = String.format(
                        "Welcome to Currency Converter, %s! You will receive SMS alerts for your currency rate alerts.",
                        name
                    );
                    notificationService.sendSms(phoneNumber, welcomeMessage);
                    logger.info("✅ Welcome SMS sent to: " + phoneNumber);
                } catch (Exception smsException) {
                    logger.warning("⚠️ Failed to send welcome SMS: " + smsException.getMessage());
                }
            }
            
            return savedUser;
            
        } catch (Exception e) {
            logger.severe("❌ Error registering user: " + e.getMessage());
            throw new RuntimeException("Failed to register user: " + e.getMessage());
        }
    }
    
    /**
     * Get user by ID
     */
    public User getUser(String userId) {
        try {
            return userRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        } catch (Exception e) {
            logger.severe("Error fetching user: " + e.getMessage());
            throw new RuntimeException("Failed to fetch user");
        }
    }
    
    /**
     * Update user profile
     */
    public User updateUser(String userId, String name, String email, String phoneNumber, Boolean notificationEnabled) {
        try {
            User user = userRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            if (name != null) user.setName(name);
            if (email != null) {
                // Check if email is already taken by another user
                Optional<User> existingUser = userRepository.findByEmail(email);
                if (existingUser.isPresent() && !existingUser.get().getUserId().equals(userId)) {
                    throw new IllegalArgumentException("Email already registered: " + email);
                }
                user.setEmail(email);
            }
            if (phoneNumber != null) {
                // Check if phone number is already taken by another user
                Optional<User> existingUser = userRepository.findByPhoneNumber(phoneNumber);
                if (existingUser.isPresent() && !existingUser.get().getUserId().equals(userId)) {
                    throw new IllegalArgumentException("Phone number already registered: " + phoneNumber);
                }
                user.setPhoneNumber(phoneNumber);
                user.setIsPhoneVerified(false); // Reset verification when phone changes
            }
            if (notificationEnabled != null) {
                user.setNotificationEnabled(notificationEnabled);
            }
            
            User updatedUser = userRepository.save(user);
            logger.info("✅ User updated successfully: " + userId);
            
            return updatedUser;
            
        } catch (Exception e) {
            logger.severe("Error updating user: " + e.getMessage());
            throw new RuntimeException("Failed to update user: " + e.getMessage());
        }
    }
    
    /**
     * Verify phone number
     */
    public User verifyPhoneNumber(String userId) {
        try {
            User user = userRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
                throw new RuntimeException("No phone number registered for user");
            }
            
            user.setIsPhoneVerified(true);
            User verifiedUser = userRepository.save(user);
            
            logger.info("✅ Phone number verified for user: " + userId);
            
            return verifiedUser;
            
        } catch (Exception e) {
            logger.severe("Error verifying phone number: " + e.getMessage());
            throw new RuntimeException("Failed to verify phone number: " + e.getMessage());
        }
    }
    
    /**
     * Send verification code (simplified - in real app, generate and store code)
     */
    public void sendVerificationCode(String userId) {
        try {
            User user = userRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
                throw new RuntimeException("No phone number registered for user");
            }
            
            // In a real application, generate a random code and store it
            String verificationCode = generateVerificationCode();
            
            String message = String.format(
                "Your Currency Converter verification code is: %s. This code will expire in 10 minutes.",
                verificationCode
            );
            
            notificationService.sendSms(user.getPhoneNumber(), message);
            logger.info("✅ Verification code sent to: " + user.getPhoneNumber());
            
        } catch (Exception e) {
            logger.severe("Error sending verification code: " + e.getMessage());
            throw new RuntimeException("Failed to send verification code: " + e.getMessage());
        }
    }
    
    /**
     * Get all users with verified phone numbers and notifications enabled
     */
    public List<User> getUsersWithVerifiedPhoneAndNotifications() {
        try {
            return userRepository.findUsersWithVerifiedPhoneAndNotifications();
        } catch (Exception e) {
            logger.severe("Error fetching users with notifications: " + e.getMessage());
            throw new RuntimeException("Failed to fetch users");
        }
    }
    
    /**
     * Check if user exists
     */
    public boolean userExists(String userId) {
        return userRepository.existsByUserId(userId);
    }
    
    /**
     * Generate a simple verification code (for demo purposes)
     */
    private String generateVerificationCode() {
        return String.valueOf((int) (Math.random() * 900000) + 100000); // 6-digit code
    }
}