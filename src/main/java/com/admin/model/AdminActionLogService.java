package com.admin.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class AdminActionLogService {
    
    @Autowired
    private AdminActionLogRepository repository;
    
    /**
     * 記錄管理員操作
     */
    public AdminActionLog logAction(Integer adminId, String action, String details) {
        AdminActionLog log = new AdminActionLog();
        log.setAdminId(adminId);
        log.setAction(action);
        log.setDetails(details);
        log.setTimestamp(new Timestamp(System.currentTimeMillis()));
        return repository.save(log);
    }
    
    /**
     * 查詢特定管理員的日誌
     */
    public List<AdminActionLog> getLogsByAdminId(Integer adminId) {
        return repository.findByAdminIdOrderByTimestampDesc(adminId);
    }
    
    /**
     * 查詢所有日誌
     */
    public List<AdminActionLog> getAllLogs() {
        return repository.findAllByOrderByTimestampDesc();
    }
}
