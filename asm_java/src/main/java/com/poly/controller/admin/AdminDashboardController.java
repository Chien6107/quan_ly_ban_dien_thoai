package com.poly.controller.admin;

import com.poly.dao.OrderDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private OrderDAO orderDAO;

    @GetMapping("/revenue")
    public String dashboard(Model model) {
        // Lấy tháng và năm hiện tại
        LocalDate currentDate = LocalDate.now();
        int currentMonth = currentDate.getMonthValue();
        int currentYear = currentDate.getYear();

        // Tính tổng doanh thu tháng này từ Database
        Double revenue = orderDAO.getRevenueByMonthYear(currentMonth, currentYear);
        
        model.addAttribute("revenue", revenue != null ? revenue : 0.0);
        model.addAttribute("month", currentMonth);
        model.addAttribute("year", currentYear);
        
        return "admin/dashboard"; // Trả về trang giao diện dashboard.html
    }
}