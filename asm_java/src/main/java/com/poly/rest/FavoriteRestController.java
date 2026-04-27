package com.poly.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import com.poly.dao.AccountDAO;
import com.poly.dao.FavoriteDAO;
import com.poly.dao.ProductDAO;
import com.poly.entity.Account;
import com.poly.entity.Favorite;
import com.poly.entity.Product;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteRestController {

    @Autowired FavoriteDAO favoriteDAO;
    @Autowired AccountDAO accountDAO;
    @Autowired ProductDAO productDAO;

    @PostMapping("/toggle/{productId}")
    public ResponseEntity<Map<String, Object>> toggleFavorite(@PathVariable("productId") Integer productId, Authentication auth) {
        Map<String, Object> response = new HashMap<>();
        
        // Kiểm tra đăng nhập
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            response.put("status", "unauthorized");
            return ResponseEntity.ok(response);
        }

        // Lấy thông tin user (thường hoặc Google)
        String username = auth.getName();
        if (auth.getPrincipal() instanceof OAuth2User) {
            username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        Favorite existingFav = favoriteDAO.findByUsernameAndProductId(username, productId);
        
        if (existingFav != null) {
            // Nếu đã thích rồi -> Bấm lại sẽ là Bỏ thích (Xóa)
            favoriteDAO.delete(existingFav);
            response.put("status", "removed");
        } else {
            // Nếu chưa thích -> Thêm mới
            Account acc = accountDAO.findById(username).orElse(null);
            Product prod = productDAO.findById(productId).orElse(null);
            
            if (acc != null && prod != null) {
                Favorite fav = new Favorite();
                fav.setAccount(acc);
                fav.setProduct(prod);
                favoriteDAO.save(fav);
                response.put("status", "added");
            }
        }
        
        return ResponseEntity.ok(response);
    }
}