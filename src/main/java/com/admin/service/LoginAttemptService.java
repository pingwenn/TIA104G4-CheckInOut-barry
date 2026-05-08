package com.admin.service;

import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    
    private final int MAX_ATTEMPTS = 5;
    private final int LOCK_TIME_MINUTES = 15;
    
    // 使用 ConcurrentHashMap 記錄登入嘗試
    private Map<String, LoginAttempt> attemptsCache = new ConcurrentHashMap<>();
    
    /**
     * 登入失敗，記錄一次
     */
    public void loginFailed(String email) {
        LoginAttempt attempt = attemptsCache.getOrDefault(email, new LoginAttempt());
        
        // 如果已經鎖定，檢查是否過期
        if (attempt.isLocked()) {
            if (ChronoUnit.MINUTES.between(attempt.getLockTime(), LocalDateTime.now()) >= LOCK_TIME_MINUTES) {
                // 鎖定時間已過，重置
                attempt = new LoginAttempt();
            } else {
                return; // 仍在鎖定中
            }
        }
        
        attempt.increment();
        attemptsCache.put(email, attempt);
    }
    
    /**
     * 登入成功，清除記錄
     */
    public void loginSucceeded(String email) {
        attemptsCache.remove(email);
    }
    
    /**
     * 檢查是否已被鎖定
     */
    public boolean isBlocked(String email) {
        LoginAttempt attempt = attemptsCache.get(email);
        if (attempt == null) {
            return false;
        }
        
        // 如果已鎖定，檢查是否過期
        if (attempt.isLocked()) {
            if (ChronoUnit.MINUTES.between(attempt.getLockTime(), LocalDateTime.now()) >= LOCK_TIME_MINUTES) {
                attemptsCache.remove(email);
                return false;
            }
            return true;
        }
        
        return attempt.getAttempts() >= MAX_ATTEMPTS;
    }
    
    /**
     * 獲取剩餘鎖定時間（分鐘）
     */
    public long getRemainingLockTime(String email) {
        LoginAttempt attempt = attemptsCache.get(email);
        if (attempt == null || !attempt.isLocked()) {
            return 0;
        }
        
        long minutesPassed = ChronoUnit.MINUTES.between(attempt.getLockTime(), LocalDateTime.now());
        return Math.max(0, LOCK_TIME_MINUTES - minutesPassed);
    }
    
    /**
     * 內部類，記錄登入嘗試資訊
     */
    private static class LoginAttempt {
        private int attempts;
        private LocalDateTime lockTime;
        
        public LoginAttempt() {
            this.attempts = 0;
        }
        
        public void increment() {
            attempts++;
            if (attempts >= 5) {
                lockTime = LocalDateTime.now();
            }
        }
        
        public int getAttempts() {
            return attempts;
        }
        
        public boolean isLocked() {
            return lockTime != null;
        }
        
        public LocalDateTime getLockTime() {
            return lockTime;
        }
    }
}
