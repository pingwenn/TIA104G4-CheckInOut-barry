package com.admin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.admin.model.Admin;
import com.admin.model.AdminRepository;

import java.util.List;

@Service
public class AdminPasswordMigrationService {
    
    @Autowired
    private AdminRepository repository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 一次性遷移：將明文密碼轉為 BCrypt 加密
     * 執行後請標記為 @Deprecated 或刪除此類別
     */
    @Transactional
    public String migratePasswords() {
        List<Admin> admins = repository.findAll();
        int migratedCount = 0;
        int skippedCount = 0;
        
        for (Admin admin : admins) {
            String password = admin.getAdminPassword();
            
            // 檢查是否已加密（BCrypt 密碼以 $2a$ 開頭）
            if (password != null && !password.startsWith("$2a$")) {
                admin.setAdminPassword(passwordEncoder.encode(password));
                repository.save(admin);
                migratedCount++;
                System.out.println("Migrated admin: " + admin.getEmail());
            } else {
                skippedCount++;
            }
        }
        
        String result = String.format("Password migration completed. Total migrated: %d, Skipped (already encrypted): %d", 
            migratedCount, skippedCount);
        System.out.println(result);
        return result;
    }
    
    /**
     * 檢查有多少密碼需要遷移
     */
    public String checkPasswordStatus() {
        List<Admin> admins = repository.findAll();
        int plainTextCount = 0;
        int encryptedCount = 0;
        
        for (Admin admin : admins) {
            String password = admin.getAdminPassword();
            if (password != null && password.startsWith("$2a$")) {
                encryptedCount++;
            } else {
                plainTextCount++;
            }
        }
        
        return String.format("Total admins: %d, Encrypted: %d, Plain text: %d", 
            admins.size(), encryptedCount, plainTextCount);
    }
}
