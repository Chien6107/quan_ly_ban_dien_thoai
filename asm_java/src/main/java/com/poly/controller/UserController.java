package com.poly.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.poly.dao.AccountDAO;
import com.poly.entity.Account;

@Controller
public class UserController {
    
    @Autowired 
    private AccountDAO accountDAO;

    // 1. Giao diện trang cá nhân
    @GetMapping("/profile")
    public String profile(Model model, Authentication auth) {
        if (auth != null) {
            String username = auth.getName();
            String avatarUrl = "https://cdn-icons-png.flaticon.com/512/149/149071.png"; // Avatar mặc định
            
            // Nếu là tài khoản Google, lấy thông tin từ OAuth2
            if (auth.getPrincipal() instanceof OAuth2User) {
                OAuth2User oauth2User = (OAuth2User) auth.getPrincipal();
                username = oauth2User.getAttribute("email"); // Dùng email làm ID
                avatarUrl = oauth2User.getAttribute("picture"); // Lấy link ảnh từ Google
            }
            
            Account account = accountDAO.findById(username).orElse(null);
            
            model.addAttribute("account", account);
            model.addAttribute("avatar", avatarUrl);
        }
        return "security/profile";
    }

    // 2. Xử lý lưu thông tin cập nhật
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam("fullname") String fullname, 
                                @RequestParam("email") String email, 
                                Authentication auth) {
        if (auth != null) {
            String username = auth.getName();
            
            // Nếu là tài khoản Google
            if (auth.getPrincipal() instanceof OAuth2User) {
                username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
            }
            
            Account acc = accountDAO.findById(username).orElse(null);
            if (acc != null) {
                acc.setFullname(fullname); // Cập nhật tên
                acc.setEmail(email);       // Cập nhật email
                accountDAO.save(acc);      // Lưu xuống Database
            }
        }
        return "redirect:/profile?success=true"; // Chuyển hướng lại trang profile kèm thông báo thành công
    }
}