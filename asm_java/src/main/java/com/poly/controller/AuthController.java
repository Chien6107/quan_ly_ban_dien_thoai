package com.poly.controller;

import com.poly.dao.AccountDAO;
import com.poly.dao.AuthorityDAO;
import com.poly.dao.RoleDAO;
import com.poly.entity.Account;
import com.poly.entity.Authority;

// Thêm 2 thư viện này để xử lý đăng xuất
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    
    @Autowired AccountDAO accountDAO;
    @Autowired RoleDAO roleDAO;
    @Autowired AuthorityDAO authorityDAO;
    @Autowired PasswordEncoder passwordEncoder; // Thêm mã hóa mật khẩu

    // 1. Mở trang Đăng nhập
    @GetMapping("/login")
    public String login() { 
        return "security/login"; 
    }

    // 2. Mở trang Đăng ký
    @GetMapping("/register")
    public String register() { 
        return "security/register"; 
    }

    // 3. Xử lý Đăng ký tài khoản mới
    @PostMapping("/register")
    public String processRegister(Account account, Model model) {
        if(accountDAO.existsById(account.getUsername())) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "security/register";
        }
        
        // Mã hóa mật khẩu trước khi lưu
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        
        // Set ảnh mặc định nếu chưa có
        if (account.getPhoto() == null || account.getPhoto().isEmpty()) {
            account.setPhoto("user.png");
        }
        
        // Đảm bảo tài khoản mới luôn được kích hoạt
        account.setActive(true); 
        
        accountDAO.save(account);
        
        // Cấp quyền mặc định là USER (Khách hàng)
        Authority auth = new Authority();
        auth.setAccount(account);
        auth.setRole(roleDAO.findById("USER").get());
        authorityDAO.save(auth);
        
        return "redirect:/login?registered=true";
    }

    // 4. Lưu User khi đăng nhập Google thành công
    @GetMapping("/oauth2/success")
    public String oauth2Success(OAuth2AuthenticationToken oauth2, HttpServletRequest request) throws ServletException {
        String email = oauth2.getPrincipal().getAttribute("email");
        String name = oauth2.getPrincipal().getAttribute("name");
        String picture = oauth2.getPrincipal().getAttribute("picture"); // Lấy Avatar Google
        
        Account account = accountDAO.findById(email).orElse(null);
        
        if(account != null) {
            // NẾU TÀI KHOẢN ĐÃ TỒN TẠI -> KIỂM TRA XEM CÓ BỊ KHÓA KHÔNG
            boolean isActive = (account.getActive() != null) ? account.getActive() : true;
            
            if(!isActive) {
                // Nếu bị khóa, ép buộc đăng xuất và văng ra trang báo lỗi
                request.logout(); 
                return "redirect:/login?error=true&locked=true"; 
            }
            
            // Cập nhật lại ảnh đại diện nếu đang dùng ảnh mặc định
            if(account.getPhoto() == null || account.getPhoto().equals("user.png")) {
                account.setPhoto(picture);
                accountDAO.save(account);
            }
            
        } else {
            // NẾU CHƯA TỒN TẠI -> TẠO MỚI (Dùng email làm ID tài khoản Google)
            Account acc = new Account();
            acc.setUsername(email);
            
            // Tạo mật khẩu ngẫu nhiên và mã hóa cho TK Google
            String randomPass = Long.toHexString(System.currentTimeMillis());
            acc.setPassword(passwordEncoder.encode(randomPass));
            
            acc.setFullname(name);
            acc.setEmail(email);
            acc.setPhoto(picture); // Lưu link ảnh Google vào Database
            acc.setActive(true);   // Tài khoản mới từ Google luôn được kích hoạt
            accountDAO.save(acc);
            
            Authority auth = new Authority();
            auth.setAccount(acc);
            auth.setRole(roleDAO.findById("USER").get());
            authorityDAO.save(auth);
        }
        
        return "redirect:/";
    }
}