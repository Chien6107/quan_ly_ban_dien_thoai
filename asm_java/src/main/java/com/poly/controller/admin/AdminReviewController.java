package com.poly.controller.admin;

import com.poly.dao.ReviewDAO;
import com.poly.entity.Review;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    @Autowired
    ReviewDAO reviewDAO;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", reviewDAO.findAllByOrderByCreateDateDesc());
        return "admin/review/list";
    }

    // THÊM MỚI: Nút bấm Duyệt bình luận
    @GetMapping("/approve/{id}")
    public String approve(@PathVariable("id") Long id) {
        Review r = reviewDAO.findById(id).orElse(null);
        if (r != null) {
            r.setIsApproved(true); // Đổi trạng thái sang Đã Duyệt
            reviewDAO.save(r);
        }
        return "redirect:/admin/reviews";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        reviewDAO.deleteById(id);
        return "redirect:/admin/reviews";
    }
}