package com.poly.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession; // Dùng javax.servlet.http.HttpSession nếu bạn xài Spring Boot 2
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    @PostMapping("/add/{productId}")
    public ResponseEntity<?> addToCart(@PathVariable("productId") Integer productId, HttpSession session) {
        try {
            // 1. Lấy giỏ hàng từ Session (nếu chưa có thì tạo một Map mới)
            // Cấu trúc: Map<Mã sản phẩm, Số lượng>
            @SuppressWarnings("unchecked")
            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
            if (cart == null) {
                cart = new HashMap<>();
            }

            // 2. Thêm sản phẩm vào giỏ hoặc tăng số lượng lên 1 nếu đã tồn tại
            cart.put(productId, cart.getOrDefault(productId, 0) + 1);

            // 3. Cập nhật lại giỏ hàng vào Session
            session.setAttribute("cart", cart);

            // 4. Trả về phản hồi dạng JSON báo thành công
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("totalItems", cart.size()); // Tổng số loại sản phẩm trong giỏ

            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi khi thêm vào giỏ hàng");
        }
    }

    // ==========================================
    // THÊM MỚI 1: API Cập nhật số lượng sản phẩm (Khi bấm tăng/giảm trên giỏ hàng)
    // ==========================================
    @PostMapping("/update/{productId}")
    public ResponseEntity<?> updateCart(@PathVariable("productId") Integer productId, 
                                        @RequestParam("qty") Integer qty, 
                                        HttpSession session) {
        try {
            @SuppressWarnings("unchecked")
            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
            if (cart != null && cart.containsKey(productId)) {
                if (qty > 0) {
                    cart.put(productId, qty); // Cập nhật số lượng mới
                } else {
                    cart.remove(productId); // Nếu khách nhập số 0 thì xóa luôn sản phẩm
                }
                session.setAttribute("cart", cart);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ==========================================
    // THÊM MỚI 2: API Xóa sản phẩm khỏi giỏ hàng (Khi bấm nút Xóa)
    // ==========================================
    @PostMapping("/remove/{productId}")
    public ResponseEntity<?> removeCart(@PathVariable("productId") Integer productId, HttpSession session) {
        try {
            @SuppressWarnings("unchecked")
            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
            if (cart != null) {
                cart.remove(productId); // Xóa ID sản phẩm khỏi Map trong Session
                session.setAttribute("cart", cart);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}