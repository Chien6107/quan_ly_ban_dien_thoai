package com.poly.rest;

import com.poly.dao.SupportMessageDAO;
import com.poly.entity.SupportMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {

    @Autowired SupportMessageDAO chatDAO;

    private String getUsername(Authentication auth) {
        String username = auth.getName();
        if (auth.getPrincipal() instanceof OAuth2User) {
            username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }
        return username;
    }

    // 1. Lấy lịch sử chat
    @GetMapping("/history")
    public ResponseEntity<?> getHistory(@RequestParam(value = "user", defaultValue = "") String targetUser, Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) 
            return ResponseEntity.badRequest().body("Chưa đăng nhập");

        String currentUser = getUsername(auth);
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAF"));
        
        String user1 = isAdmin ? "ADMIN" : currentUser;
        String user2 = isAdmin ? targetUser : "ADMIN";

        return ResponseEntity.ok(chatDAO.getChatHistory(user1, user2));
    }

    // 2. Gửi tin nhắn
    @PostMapping("/send")
    public ResponseEntity<?> sendMsg(@RequestParam("content") String content, 
                                     @RequestParam(value = "receiver", defaultValue = "ADMIN") String receiver, 
                                     Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) 
            return ResponseEntity.badRequest().build();

        String currentUser = getUsername(auth);
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAF"));
        
        SupportMessage msg = new SupportMessage();
        msg.setSender(isAdmin ? "ADMIN" : currentUser);
        msg.setReceiver(isAdmin ? receiver : "ADMIN");
        msg.setContent(content);
        msg.setSendTime(new Date());
        
        chatDAO.save(msg);
        return ResponseEntity.ok(msg);
    }

    // 3. THÊM MỚI: API Lấy danh sách Khách hàng đang cần Hỗ trợ (Dành riêng cho Admin Widget)
    @GetMapping("/users")
    public ResponseEntity<?> getUsers(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.badRequest().build();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAF"));
        if (!isAdmin) return ResponseEntity.badRequest().build(); // Chỉ Admin mới được lấy danh sách này
        
        return ResponseEntity.ok(chatDAO.getUniqueUsers());
    }
}