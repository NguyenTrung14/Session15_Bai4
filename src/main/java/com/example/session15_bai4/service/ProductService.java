package com.example.session15_bai4.service;

import com.example.session15_bai4.exception.BusinessException;
import com.example.session15_bai4.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public int applyBlackFridayDiscount(String categoryName, Double discountPercentage) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new BusinessException("Tên danh mục không được để trống");
        }

        if (discountPercentage == null) {
            throw new BusinessException("Phần trăm giảm giá không được để trống");
        }

        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new BusinessException("Phần trăm giảm giá phải nằm trong khoảng từ 0 đến 100");
        }

        int updatedRows = productRepository.applyDiscountToActiveProducts(
                categoryName.trim(),
                discountPercentage
        );

        if (updatedRows == 0) {
            throw new BusinessException("Không tìm thấy sản phẩm nào để cập nhật");
        }

        return updatedRows;
    }
}