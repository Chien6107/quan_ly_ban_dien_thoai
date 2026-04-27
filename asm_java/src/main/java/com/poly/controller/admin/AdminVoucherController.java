package com.poly.controller.admin;

import com.poly.dao.VoucherDAO;
import com.poly.entity.Voucher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/vouchers")
public class AdminVoucherController {

    @Autowired
    VoucherDAO voucherDAO;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("vouchers", voucherDAO.findAll());
        return "admin/voucher/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("voucher", new Voucher());
        return "admin/voucher/form";
    }

    @GetMapping("/edit/{code}")
    public String edit(Model model, @PathVariable("code") String code) {
        Voucher voucher = voucherDAO.findById(code).orElse(new Voucher());
        model.addAttribute("voucher", voucher);
        return "admin/voucher/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("voucher") Voucher voucher) {
        voucherDAO.save(voucher);
        return "redirect:/admin/vouchers";
    }

    @GetMapping("/delete/{code}")
    public String delete(@PathVariable("code") String code) {
        voucherDAO.deleteById(code);
        return "redirect:/admin/vouchers";
    }
}