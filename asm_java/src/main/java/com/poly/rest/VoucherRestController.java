package com.poly.rest;

import com.poly.dao.VoucherDAO;
import com.poly.entity.Voucher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/voucher")
public class VoucherRestController {
    @Autowired
    VoucherDAO voucherDAO;

    @GetMapping("/check")
    public ResponseEntity<?> checkVoucher(@RequestParam("code") String code) {
        Voucher voucher = voucherDAO.findById(code).orElse(null);
        if (voucher != null) {
            return ResponseEntity.ok(voucher);
        }
        return ResponseEntity.badRequest().body("Mã giảm giá không hợp lệ hoặc đã hết hạn!");
    }
}