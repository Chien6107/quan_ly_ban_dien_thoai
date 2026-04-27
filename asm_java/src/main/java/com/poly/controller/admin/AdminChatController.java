package com.poly.controller.admin;

import com.poly.dao.SupportMessageDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/chat")
public class AdminChatController {
    
    @Autowired SupportMessageDAO chatDAO;

    @GetMapping
    public String chatPage(Model model) {
        model.addAttribute("users", chatDAO.getUniqueUsers());
        return "admin/chat/list";
    }
}