package com.admin.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service("AdminService")
public class AdminService implements UserDetailsService {
	
	@Autowired
	private AdminRepository repository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	// Spring Security 的 UserDetailsService 方法
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Admin admin = repository.findByEmail(username);
		if (admin == null) {
			throw new UsernameNotFoundException("User not found with email: " + username);
		}
		return admin;
	}
	
	// 搜尋方法
    public List<Admin> searchAdmins(String keyword, Byte status, Byte permissions){
        
    	if (keyword == null) {
    		// 如果只有狀態或權限的篩選
            if (status != null && permissions == null) {
                return repository.findByStatus(status);
            } else if (permissions != null && status == null) {
                return repository.findByPermissions(permissions);
            } else if (status != null && permissions != null) {
                return repository.findByStatusAndPermissions(status, permissions);
            } else {
                return repository.findAll();
            }
        }
    	
    	// keyword 不為 null，處理搜索邏輯
        String trimmedKeyword = keyword.trim();
        if (trimmedKeyword.isEmpty()) {
            return repository.findAll();
        }
        
        // 有關鍵字的搜尋
        if (status != null && permissions == null) {
            return repository.findByStatusAndKeyword(status, trimmedKeyword);
        } else if (permissions != null && status == null) {
            return repository.findByPermissionsAndKeyword(permissions, trimmedKeyword);
        } else if (status != null && permissions != null) {
            return repository.searchAdmins(trimmedKeyword, status, permissions);
        } else {
            return repository.findByKeyword(trimmedKeyword);
        }
    }
	
	// 登入方法（改由 Spring Security 處理，保留以相容舊代碼）
	public Admin adminLogin(String email, String password) {
		Admin admin = repository.findByEmail(email);
		if (admin != null && passwordEncoder.matches(password, admin.getAdminPassword())) {
			return admin;
		}
		return null;
	}
	
	// 新增管理員（密碼加密）
	public Admin insert(Admin admin) {
		// 加密密碼
		if (admin.getAdminPassword() != null) {
			admin.setAdminPassword(passwordEncoder.encode(admin.getAdminPassword()));
		}
		return repository.save(admin);
	}
	
	// 更新管理員
	public Admin update(Admin admin) {
        try {
            // 確保必要欄位不為 null
            Optional.ofNullable(admin.getAdminId()).orElseThrow(() -> new IllegalArgumentException("Admin ID must not be null"));
            Optional.ofNullable(admin.getAdminAccount()).orElseThrow(() -> new IllegalArgumentException("Admin account must not be null"));
            
            // 驗證 email 格式
            if (admin.getEmail() != null && !admin.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
            
            // 驗證電話號碼格式
            if (admin.getPhoneNumber() != null && !admin.getPhoneNumber().matches("^\\d{10}$")) {
                throw new IllegalArgumentException("Invalid phone number format");
            }
            
            // 檢查密碼是否需要加密（如果和資料庫中的不同）
            Admin existing = repository.findById(admin.getAdminId()).orElse(null);
            if (existing != null && !admin.getAdminPassword().equals(existing.getAdminPassword())) {
                // 檢查是否已是加密格式（BCrypt 以 $2a$ 開頭）
                if (!admin.getAdminPassword().startsWith("$2a$")) {
                    admin.setAdminPassword(passwordEncoder.encode(admin.getAdminPassword()));
                }
            }
            
            return repository.save(admin);
        } catch (Exception e) {
            throw new RuntimeException("Error updating admin: " + e.getMessage(), e);
        }
    }
	
	// 刪除管理員
	public void delete(Integer adminId) {
		if(repository.existsById(adminId))
			repository.deleteById(adminId);
	}
	
	// 查詢單一管理員
	public Admin getById(Integer adminId) {
		Optional<Admin> optional = repository.findById(adminId);
		return optional.orElse(null);
	}
	
	// 查詢所有管理員
	public List<Admin> getAll(int currentPage){
		return repository.findAll();
	}
	
	// 根據 Email 查詢管理員
	public Admin getByEmail(String email) {
		return repository.findByEmail(email);
	}
}
