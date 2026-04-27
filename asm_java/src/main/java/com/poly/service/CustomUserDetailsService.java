package com.poly.service;

import com.poly.dao.AccountDAO;
import com.poly.entity.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AccountDAO accountDAO;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Tìm tài khoản trong Database
        Account account = accountDAO.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        // Lấy danh sách quyền (Roles)
        String[] roles = account.getAuthorities().stream()
                .map(auth -> auth.getRole().getId().trim())
                .toArray(String[]::new);

        // Lấy trạng thái hoạt động một cách an toàn (tránh lỗi NullPointerException)
        // Nếu account.getActive() bị null (do tài khoản cũ trong DB), thì mặc định là true
        boolean isActive = (account.getActive() != null) ? account.getActive() : true;

        // THÊM CHỨC NĂNG CHẶN TÀI KHOẢN BỊ KHÓA: Sử dụng .disabled()
        return User.withUsername(account.getUsername().trim())
                .password(account.getPassword().trim())
                .roles(roles)
                .disabled(!isActive) // <--- CHẶN đăng nhập nếu isActive = false (Bị khóa)
                .build();
    }
}