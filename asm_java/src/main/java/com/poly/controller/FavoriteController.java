package com.poly.controller;

import com.poly.dao.FavoriteDAO;
import com.poly.entity.Favorite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class FavoriteController {

    @Autowired
    FavoriteDAO favoriteDAO;

    @GetMapping("/favorite")
    public String viewFavorites(Model model, Authentication auth) {
        // Kiểm tra nếu chưa đăng nhập thì chuyển hướng về trang login
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login"; 
        }

        // Lấy username của tài khoản thường hoặc tài khoản Google
        String username = auth.getName();
        if (auth.getPrincipal() instanceof OAuth2User) {
            username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }

        // Lấy danh sách yêu thích và đẩy lên giao diện
        List<Favorite> favorites = favoriteDAO.findByAccountUsername(username);
        model.addAttribute("favorites", favorites);
        
        // Trả về giao diện html
        return "product/favorite"; 
    }
}