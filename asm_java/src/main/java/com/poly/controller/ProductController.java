package com.poly.controller;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.poly.dao.*; // Import tat ca DAO
import com.poly.entity.Product;

@Controller
public class ProductController {
    
    @Autowired ProductDAO pdao;
    @Autowired CategoryDAO cdao;
    
    // TIÊM THÊM 3 DAO MỚI Ở ĐÂY
    @Autowired EventDAO eventDAO;
    @Autowired VoucherDAO voucherDAO;
    @Autowired ReviewDAO reviewDAO;
    
    // THÊM MỚI: TIÊM BANNER DAO ĐỂ LẤY SLIDER
    @Autowired BannerDAO bannerDAO;

    // Trang chủ
    @RequestMapping("/")
    public String index(Model model, @RequestParam("p") Optional<Integer> p) {
        Pageable pageable = PageRequest.of(p.orElse(0), 8);
        Page<Product> page = pdao.findAll(pageable);
        
        model.addAttribute("items", page); 
        model.addAttribute("cates", cdao.findAll()); 
        
        // TRUYỀN DỮ LIỆU SỰ KIỆN, VOUCHER, ĐÁNH GIÁ SANG VIEW
        model.addAttribute("events", eventDAO.findAll());
        model.addAttribute("vouchers", voucherDAO.findAll());
        model.addAttribute("reviews", reviewDAO.findTopReviews());
        
        // THÊM MỚI: TRUYỀN DANH SÁCH BANNER (ACTIVE) RA TRANG CHỦ
        model.addAttribute("banners", bannerDAO.findByActiveTrue());
        
        return "product/list"; 
    }

    // Trang danh sách kết hợp tìm kiếm...
    @RequestMapping("/product/list")
    public String list(Model model, 
                       @RequestParam("cid") Optional<String> cid, 
                       @RequestParam("keywords") Optional<String> kw,
                       @RequestParam("p") Optional<Integer> p) {
        
        Pageable pageable = PageRequest.of(p.orElse(0), 8);
        Page<Product> page;
        
        if (cid.isPresent() && !cid.get().isBlank()) {
            page = pdao.findByCategoryId(cid.get(), pageable);
        } else if (kw.isPresent() && !kw.get().isBlank()) {
            page = pdao.findByKeywords(kw.get(), pageable);
        } else {
            page = pdao.findAll(pageable);
        }
        
        model.addAttribute("items", page);
        model.addAttribute("cates", cdao.findAll());
        
        // TRUYỀN DỮ LIỆU SỰ KIỆN, VOUCHER, ĐÁNH GIÁ SANG VIEW
        model.addAttribute("events", eventDAO.findAll());
        model.addAttribute("vouchers", voucherDAO.findAll());
        model.addAttribute("reviews", reviewDAO.findTopReviews());
        
        // THÊM MỚI: TRUYỀN DANH SÁCH BANNER (ACTIVE) RA TRANG TÌM KIẾM
        model.addAttribute("banners", bannerDAO.findByActiveTrue());
        
        return "product/list";
    }

    // Trang chi tiết (Giữ nguyên của bạn)
    @RequestMapping("/product/detail/{id}")
    public String detail(Model model, @PathVariable("id") Integer id) {
        Product item = pdao.findById(id).orElse(null);
        model.addAttribute("item", item);
        
        if(item != null) {
            Page<Product> relatedPage = pdao.findByCategoryId(item.getCategory().getId(), PageRequest.of(0, 4));
            model.addAttribute("related", relatedPage.getContent());
            
            // THÊM MỚI DUY NHẤT DÒNG NÀY: Truyền danh sách bình luận ĐÃ DUYỆT của riêng sản phẩm này ra View
            model.addAttribute("productReviews", reviewDAO.findApprovedByProductId(id));
        }
        
        return "product/detail";
    }
}