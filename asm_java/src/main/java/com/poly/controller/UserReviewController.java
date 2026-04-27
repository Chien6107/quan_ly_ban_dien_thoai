package com.poly.controller;

import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.poly.dao.AccountDAO;
import com.poly.dao.ProductDAO;
import com.poly.dao.ReviewDAO;
import com.poly.entity.Account;
import com.poly.entity.Product;
import com.poly.entity.Review;

@Controller
public class UserReviewController {

    @Autowired ReviewDAO reviewDAO;
    @Autowired ProductDAO productDAO;
    @Autowired AccountDAO accountDAO;

    // Lắng nghe Form Đánh giá từ trang Chi tiết sản phẩm
    @PostMapping("/review/add")
    public String addReview(@RequestParam("productId") Integer productId,
                            @RequestParam("rating") Integer rating,
                            @RequestParam("comment") String comment,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        
        // 1. Kiểm tra đăng nhập
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login"; // Chưa đăng nhập thì bắt đăng nhập
        }
        
        // 2. Lấy User
        String username = auth.getName();
        if (auth.getPrincipal() instanceof OAuth2User) {
            username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }
        
        Account account = accountDAO.findById(username).orElse(null);
        Product product = productDAO.findById(productId).orElse(null);

        // 3. Lưu Review (Mặc định chưa duyệt)
        if (account != null && product != null) {
            Review r = new Review();
            r.setAccount(account);
            r.setProduct(product);
            r.setRating(rating);
            r.setComment(comment);
            r.setCreateDate(new Date());
            r.setIsApproved(false); // Lưu ý: isApproved = false (Chờ duyệt)
            reviewDAO.save(r);
            
            // Gửi thông báo thành công về giao diện
            redirectAttributes.addFlashAttribute("message", "Đánh giá của bạn đã được gửi và đang chờ Admin kiểm duyệt!");
        }
        
        return "redirect:/product/detail/" + productId;
    }
}