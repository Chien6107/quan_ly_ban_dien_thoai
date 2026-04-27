package com.poly.controller;

import com.poly.dao.AccountDAO;
import com.poly.dao.OrderDAO;
import com.poly.dao.OrderDetailDAO;
import com.poly.dao.ProductDAO;
import com.poly.entity.Order;
import com.poly.entity.OrderDetail;
import com.poly.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired private OrderDAO orderDAO;
    @Autowired private ProductDAO productDAO;
    @Autowired private OrderDetailDAO orderDetailDAO;
    @Autowired private AccountDAO accountDAO;

    // --- HIỂN THỊ DANH SÁCH ĐƠN HÀNG ---
    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderDAO.findAll());
        return "admin/order/list";
    }

    // --- XEM CHI TIẾT ĐƠN HÀNG ---
    @GetMapping("/detail/{id}")
    public String orderDetail(@PathVariable("id") Long id, Model model) {
        Order order = orderDAO.findById(id).orElse(null);
        model.addAttribute("order", order);
        return "admin/order/detail";
    }

    // --- XÓA ĐƠN HÀNG ---
    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable("id") Long id) {
        orderDAO.deleteById(id);
        return "redirect:/admin/orders";
    }

    // --- CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG ---
    @PostMapping("/update-status/{id}")
    public String updateStatus(@PathVariable("id") Long id, @RequestParam("status") String status) {
        Order order = orderDAO.findById(id).orElse(null);
        if (order != null) {
            order.setStatus(status); 
            orderDAO.save(order);
        }
        return "redirect:/admin/orders/detail/" + id;
    }

    // --- HIỂN THỊ FORM TẠO ĐƠN TẠI QUẦY (POS) ---
    @GetMapping("/pos/create")
    public String posCreateForm(Model model) {
        model.addAttribute("products", productDAO.findAll()); 
        return "admin/order/create-pos";
    }

    // --- LƯU ĐƠN HÀNG MỚI (POS) & TRỪ TỒN KHO AN TOÀN ---
    @PostMapping("/pos/save")
    public String posSaveOrder(
            @RequestParam("fullname") String fullname,
            @RequestParam("address") String address,
            @RequestParam("phone") String phone,
            @RequestParam("productId") Integer productId,
            @RequestParam("quantity") Integer quantity) {
            
        // 1. Tạo đơn chính
        Order order = new Order();
        order.setCreateDate(new Date());
        order.setAddress(address);
        order.setFullname(fullname);
        order.setPhone(phone);
        order.setStatus("DELIVERED"); 
        
        // Mặc định gắn cho tài khoản đầu tiên trong CSDL (Thường là tài khoản admin)
        order.setAccount(accountDAO.findAll().get(0)); 
        Order savedOrder = orderDAO.save(order);

        // 2. Lưu chi tiết đơn hàng
        Product product = productDAO.findById(productId).get();
        OrderDetail detail = new OrderDetail();
        detail.setOrder(savedOrder);
        detail.setProduct(product);
        detail.setPrice(product.getPrice());
        detail.setQuantity(quantity);
        orderDetailDAO.save(detail);

        // 3. Xử lý trừ tồn kho an toàn tuyệt đối (Không lỗi NullPointerException, không âm kho)
        int currentQty = (product.getQuantity() != null) ? product.getQuantity() : 0;
        product.setQuantity(Math.max(0, currentQty - quantity));
        productDAO.save(product);

        return "redirect:/admin/orders";
    }
}