package com.poly.dao;

import com.poly.entity.SupportMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SupportMessageDAO extends JpaRepository<SupportMessage, Long> {
    
    // Lấy lịch sử chat giữa 2 người (Sắp xếp theo thời gian cũ -> mới)
    @Query("SELECT m FROM SupportMessage m WHERE (m.sender = ?1 AND m.receiver = ?2) OR (m.sender = ?2 AND m.receiver = ?1) ORDER BY m.sendTime ASC")
    List<SupportMessage> getChatHistory(String user1, String user2);

    // Lấy danh sách các tài khoản đã từng nhắn tin để hiển thị cho Admin
    @Query("SELECT DISTINCT CASE WHEN m.sender = 'ADMIN' THEN m.receiver ELSE m.sender END FROM SupportMessage m WHERE m.sender != 'ADMIN' OR m.receiver != 'ADMIN'")
    List<String> getUniqueUsers();
}