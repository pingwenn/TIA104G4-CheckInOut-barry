package com.admin.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminActionLogRepository extends JpaRepository<AdminActionLog, Long> {

    /**
     * 根據管理員ID查詢日誌，按時間倒序
     */
    @Query("SELECT l FROM AdminActionLog l WHERE l.adminId = :adminId ORDER BY l.timestamp DESC")
    List<AdminActionLog> findByAdminIdOrderByTimestampDesc(Integer adminId);
    
    /**
     * 查詢所有日誌，按時間倒序
     */
    @Query("SELECT l FROM AdminActionLog l ORDER BY l.timestamp DESC")
    List<AdminActionLog> findAllByOrderByTimestampDesc();
}
