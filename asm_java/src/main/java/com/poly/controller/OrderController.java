package com.poly.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.poly.dao.AccountDAO;
import com.poly.dao.OrderDAO;
import com.poly.dao.OrderDetailDAO;
import com.poly.dao.ProductDAO;
import com.poly.dao.VoucherDAO;
import com.poly.entity.Order;
import com.poly.entity.OrderDetail;
import com.poly.entity.Product;
import com.poly.entity.Voucher;

import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {

    @Autowired OrderDAO orderDAO;
    @Autowired OrderDetailDAO orderDetailDAO;
    @Autowired ProductDAO productDAO;
    @Autowired AccountDAO accountDAO;
    @Autowired VoucherDAO voucherDAO;

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, @RequestParam(value = "error", required = false) String error) {
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        // Tính tổng tiền = Giá sản phẩm x Số lượng
        double totalAmount = 0;
        for (Integer id : cart.keySet()) {
            Product p = productDAO.findById(id).orElse(null);
            if (p != null) totalAmount += (p.getPrice() * cart.get(id));
        }
        
        model.addAttribute("totalAmount", totalAmount);
        if (error != null) model.addAttribute("message", "Có lỗi xảy ra khi đặt hàng, vui lòng thử lại!");
        return "cart/checkout"; 
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("address") String address,
                                  @RequestParam(value = "fullname", required = false) String fullname,
                                  @RequestParam(value = "phone", required = false) String phone,
                                  @RequestParam(value = "paymentMethod", defaultValue = "COD") String paymentMethod,
                                  @RequestParam(value = "voucherCode", required = false) String voucherCode,
                                  HttpSession session, Authentication auth) {
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        try {
            Order order = new Order();
            order.setCreateDate(new Date());
            order.setAddress(address);
            order.setFullname(fullname);
            order.setPhone(phone);
            
            // Xử lý tài khoản
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                String username = auth.getName();
                if (auth.getPrincipal() instanceof OAuth2User) {
                    username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
                }
                order.setAccount(accountDAO.findById(username).orElse(null));
            }

            // Trạng thái theo loại thanh toán
            if ("QR".equalsIgnoreCase(paymentMethod)) {
                order.setStatus("Chờ thanh toán");
            } else {
                order.setStatus("Chờ giao hàng (COD)");
            }
            
            // Xử lý Voucher
            if (voucherCode != null && !voucherCode.isEmpty()) {
                Voucher voucher = voucherDAO.findById(voucherCode).orElse(null);
                if (voucher != null) {
                    order.setVoucherCode(voucher.getCode());
                    order.setDiscountAmount(voucher.getDiscountAmount());
                }
            } else {
                order.setDiscountAmount(0.0);
            }
            
            Order savedOrder = orderDAO.save(order);

            // Lưu chi tiết từng sản phẩm trong giỏ
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Product product = productDAO.findById(entry.getKey()).orElse(null);
                if (product != null) {
                    OrderDetail detail = new OrderDetail();
                    detail.setOrder(savedOrder);
                    detail.setProduct(product);
                    detail.setPrice(product.getPrice());
                    detail.setQuantity(entry.getValue()); // Số lượng (thêm 1 tăng giá)
                    orderDetailDAO.save(detail);
                }
            }
            session.removeAttribute("cart"); 
            
            // Nếu là mã QR thì sang trang quét mã
            if ("QR".equalsIgnoreCase(paymentMethod)) {
                return "redirect:/order/payment-qr/" + savedOrder.getId();
            }
            // COD thì sang hoá đơn luôn
            return "redirect:/order/invoice/" + savedOrder.getId(); 
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Lỗi Checkout: " + e.getMessage());
            return "redirect:/checkout?error=true";
        }
    }

    // HIỂN THỊ TRANG QUÉT MÃ QR (Đã cộng ship, trừ voucher)
    @GetMapping("/order/payment-qr/{id}")
    public String showQRPaymentPage(@PathVariable("id") Long id, Model model) {
        Order order = orderDAO.findById(id).orElse(null);
        if (order == null) return "redirect:/";

        double total = 0;
        if(order.getOrderDetails() != null) {
            for(OrderDetail detail : order.getOrderDetails()) {
                total += detail.getPrice() * detail.getQuantity();
            }
        }
        // Cộng 30k ship
        total += 30000;
        
        // Trừ Voucher
        if(order.getDiscountAmount() != null) {
            total -= order.getDiscountAmount();
        }
        if(total < 0) total = 0;
        
        model.addAttribute("order", order);
        model.addAttribute("totalAmount", total);
        return "order/payment-qr"; 
    }

    // XÁC NHẬN ĐÃ CHUYỂN KHOẢN XONG -> MỚI XUẤT HÓA ĐƠN
    @PostMapping("/order/confirm-qr/{id}")
    public String confirmQRPaid(@PathVariable("id") Long id) {
        Order order = orderDAO.findById(id).orElse(null);
        if (order != null) {
            order.setStatus("Đã thanh toán"); // Cập nhật sang Đã thanh toán
            orderDAO.save(order);
            return "redirect:/order/invoice/" + id; // Chuyển sang xuất hóa đơn
        }
        return "redirect:/";
    }

    @GetMapping("/order/history")
    // ... Giữ nguyên các code dưới
    public String orderHistory(Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login"; 
        }
        String username = auth.getName();
        if (auth.getPrincipal() instanceof OAuth2User) {
            username = ((OAuth2User) auth.getPrincipal()).getAttribute("email");
        }
        List<Order> orders = orderDAO.findByUsername(username); 
        model.addAttribute("orders", orders);
        return "order/history";
    }

    @GetMapping("/order/invoice/{id}")
    public String showInvoice(@PathVariable("id") Long id, Model model) {
        Order order = orderDAO.findById(id).orElse(null);
        model.addAttribute("order", order);
        return "order/invoice";
    }
}