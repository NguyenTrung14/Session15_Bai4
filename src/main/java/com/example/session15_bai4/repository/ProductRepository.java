package com.example.session15_bai4.repository;

import com.example.session15_bai4.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
           UPDATE Product p
           SET p.price = p.price - (p.price * :discountPercentage / 100)
           WHERE p.categoryName = :categoryName
           AND p.status = 'ACTIVE'
           """)
    int applyDiscountToActiveProducts(
            @Param("categoryName") String categoryName,
            @Param("discountPercentage") Double discountPercentage
    );
}