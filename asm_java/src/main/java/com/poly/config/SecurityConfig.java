package com.poly.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Cấu hình mã hóa mật khẩu.
     * Sử dụng NoOpPasswordEncoder vì cơ sở dữ liệu hiện tại của bạn đang lưu mật khẩu dạng Text thuần (không mã hóa).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Tắt CSRF để tránh lỗi 403 khi submit các Form (POST/PUT/DELETE)
        http.csrf(csrf -> csrf.disable());

        // 1. Phân quyền truy cập các đường dẫn (RBAC)
        http.authorizeHttpRequests(auth -> auth
            // Cho phép tất cả mọi người truy cập tài nguyên tĩnh (hình ảnh, css, js)
            .requestMatchers("/assets/**", "/static/**", "/images/**", "/css/**", "/js/**").permitAll()
            
            // Các đường dẫn yêu cầu phải Đăng Nhập (Bất kỳ Role nào cũng được)
            .requestMatchers("/order/**", "/profile/**", "/checkout", "/favorite", "/api/favorite/**").authenticated()
            
         // Chỉ ADMIN mới được quản lý tài khoản (thêm/xóa user)
            .requestMatchers("/admin/accounts/**").hasRole("ADMIN")

            // ADMIN và STAF đều được xem doanh thu, sản phẩm, đơn hàng, pos
            .requestMatchers("/admin/revenue", "/admin/products/**", "/admin/orders/**", "/admin/pos/**").hasAnyRole("ADMIN", "STAF")
            
            // Các đường dẫn còn lại (Trang chủ, xem danh sách SP, giỏ hàng, đăng ký...) ai cũng có thể vào
            .anyRequest().permitAll()
        );

        // 2. Cấu hình đăng nhập bằng tài khoản trong Database
        http.formLogin(form -> form
            .loginPage("/login")                     // URL gọi giao diện login (GET)
            .loginProcessingUrl("/login")            // URL mà form login sẽ submit tới (POST)
            .defaultSuccessUrl("/", false)           // Đăng nhập thành công chuyển về trang chủ
            .failureUrl("/login?error=true")         // Đăng nhập sai trả về kèm tham số báo lỗi
            .permitAll()                             // QUAN TRỌNG: Phải có dòng này để không bị chặn khi đang cố đăng nhập
        );

        // 3. Cấu hình đăng nhập bằng Google OAuth2
        http.oauth2Login(oauth -> oauth
            .loginPage("/login")                               // Dùng chung trang giao diện đăng nhập
            .defaultSuccessUrl("/oauth2/success", true)        // URL xử lý logic lưu User Google vào Database sau khi thành công
        );

        // 4. Cấu hình đăng xuất
        http.logout(logout -> logout
            .logoutUrl("/logout")                              // URL gọi để đăng xuất
            .logoutSuccessUrl("/login?logout=true")            // Đăng xuất xong chuyển về trang đăng nhập kèm thông báo
            .clearAuthentication(true)                         // Xóa thông tin xác thực
            .invalidateHttpSession(true)                       // Xóa Session
            .permitAll()
        );

        return http.build();
    }
}