package com.poly.controller;

import com.poly.dao.EventDAO;
import com.poly.entity.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EventController {

    @Autowired
    private EventDAO eventDAO;

    // Bắt đường dẫn khi khách hàng click vào bài viết từ trang chủ
    @GetMapping("/event/detail/{id}")
    public String detail(Model model, @PathVariable("id") Integer id) {
        // Tìm bài viết trong Database theo ID
        Event event = eventDAO.findById(id).orElse(null);
        
        if (event != null) {
            model.addAttribute("event", event);
            return "event/detail"; // Trả về giao diện chi tiết bài viết
        }
        
        // Nếu không tìm thấy bài viết (bị admin xóa), quay về trang chủ
        return "redirect:/";
    }
}