package com.poly.controller;

import com.poly.dao.AccountDAO;
import com.poly.dao.AuthorityDAO;
import com.poly.dao.RoleDAO;
import com.poly.entity.Account;
import com.poly.entity.Authority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/accounts")
public class AdminAccountController {

    @Autowired AccountDAO accountDAO;
    @Autowired AuthorityDAO authorityDAO;
    @Autowired RoleDAO roleDAO;
    @Autowired PasswordEncoder passwordEncoder;

    // --- CODE CŨ CỦA BẠN (GIỮ NGUYÊN) ---
    @GetMapping
    public String listAccounts(@RequestParam(value = "role", defaultValue = "USER") String role, Model model) {
        List<Authority> authorities = authorityDAO.findAll().stream()
                .filter(auth -> auth.getRole().getId().trim().equalsIgnoreCase(role))
                .collect(Collectors.toList());
                
        model.addAttribute("authorities", authorities);
        model.addAttribute("currentRole", role);
        return "admin/account/list";
    }

    // --- CODE CŨ CỦA BẠN (CHỈ THÊM set Active = true) ---
    @PostMapping("/staff/add")
    public String addStaffAccount(Account account) {
        if (!accountDAO.existsById(account.getUsername())) {
            account.setPassword(passwordEncoder.encode(account.getPassword()));
            account.setPhoto("staff.png");
            
            if(account.getActive() == null) {
               account.setActive(true); // Đảm bảo tài khoản mới tạo luôn hoạt động
            }
            
            accountDAO.save(account);

            Authority auth = new Authority();
            auth.setAccount(account);
            auth.setRole(roleDAO.findById("STAF").get());
            authorityDAO.save(auth);
        }
        return "redirect:/admin/accounts?role=STAF";
    }
    
    // --- CODE CŨ CỦA BẠN (GIỮ NGUYÊN HOÀN TOÀN KHÔNG XÓA) ---
    @GetMapping("/delete/{username}")
    public String deleteAccount(@PathVariable("username") String username, @RequestParam("role") String role) {
        try {
            accountDAO.deleteById(username);
        } catch (Exception e) {
            // Log lỗi nếu tài khoản đã mua hàng
        }
        return "redirect:/admin/accounts?role=" + role;
    }

    // --- TÍNH NĂNG THÊM MỚI: Khóa/Mở Khóa tài khoản ---
    @GetMapping("/toggle-status/{username}")
    public String toggleAccountStatus(@PathVariable("username") String username, @RequestParam("role") String role) {
        Account acc = accountDAO.findById(username).orElse(null);
        if (acc != null) {
            // Lấy trạng thái hiện tại, sau đó đảo ngược lại (từ true thành false, false thành true)
            boolean currentStatus = (acc.getActive() != null) ? acc.getActive() : true;
            acc.setActive(!currentStatus);
            accountDAO.save(acc);
        }
        return "redirect:/admin/accounts?role=" + role;
    }
}