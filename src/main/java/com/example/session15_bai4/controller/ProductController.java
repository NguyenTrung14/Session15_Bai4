package com.example.session15_bai4.controller;

import com.example.session15_bai4.exception.BusinessException;
import com.example.session15_bai4.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/discount")
    public String showDiscountForm() {
        return "discount-form";
    }

    @PostMapping("/discount")
    public String applyDiscount(
            @RequestParam String categoryName,
            @RequestParam Double discountPercentage,
            Model model
    ) {
        try {
            int updatedRows = productService.applyBlackFridayDiscount(
                    categoryName,
                    discountPercentage
            );

            model.addAttribute("successMessage",
                    "Cập nhật thành công " + updatedRows + " sản phẩm");

        } catch (BusinessException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }

        return "discount-form";
    }
}