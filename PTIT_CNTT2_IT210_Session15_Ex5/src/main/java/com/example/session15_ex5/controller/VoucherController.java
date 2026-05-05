package com.example.session15_ex5.controller;

import com.example.session15_ex5.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VoucherController {

    @Autowired
    private VoucherService voucherService;

    @GetMapping("/")
    public String index() {
        return "cart";
    }

    @PostMapping("/apply-voucher")
    public String applyVoucher(@RequestParam String code, Model model) {
        Long currentUserId = 1L;
        try {
            voucherService.applyVoucher(currentUserId, code);
            model.addAttribute("success", "Áp dụng mã giảm giá thành công!");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "cart";
    }
}