Phần A - Phân tích & Đề xuất
# Phân tích tính năng giảm giá hàng loạt sản phẩm

## 1. Input từ Controller xuống Service

| Input | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| categoryName | String | Tên danh mục cần giảm giá |
| discountPercentage | Double | Phần trăm giảm giá |

Ví dụ:


categoryName = "Laptop"
discountPercentage = 15
2. Output mong đợi
Trường hợp	Kết quả
Giảm giá hợp lệ	Trả về số lượng sản phẩm đã được cập nhật
discountPercentage < 0	Báo lỗi, không cập nhật database
discountPercentage > 100	Báo lỗi, không cập nhật database
categoryName không tồn tại	Báo lỗi: Không tìm thấy sản phẩm nào để cập nhật
Chỉ có sản phẩm INACTIVE	Báo lỗi: Không tìm thấy sản phẩm ACTIVE nào để cập nhật
3. Giải pháp 1: Lấy List entity lên RAM rồi cập nhật

Repository lấy toàn bộ sản phẩm:

List<Product> findByCategoryNameAndStatus(String categoryName, String status);

Service xử lý:

List<Product> products = productRepository.findByCategoryNameAndStatus(categoryName, "ACTIVE");

for (Product product : products) {
    Double newPrice = product.getPrice() - product.getPrice() * discountPercentage / 100;
    product.setPrice(newPrice);
}

productRepository.saveAll(products);

Ưu điểm:

Dễ hiểu.
Dễ viết logic phức tạp cho từng sản phẩm.
Có thể tận dụng Dirty Checking của Hibernate.

Nhược điểm:

Phải load 50.000 entity lên RAM.
Tốn bộ nhớ.
Có thể sinh nhiều câu SQL UPDATE.
Chậm hơn khi dữ liệu lớn.
4. Giải pháp 2: Dùng JPQL UPDATE trực tiếp xuống Database

Repository viết custom query:

@Modifying
@Query("""
       UPDATE Product p
       SET p.price = p.price - (p.price * :discountPercentage / 100)
       WHERE p.categoryName = :categoryName
       AND p.status = 'ACTIVE'
       """)
int applyDiscountToActiveProducts(String categoryName, Double discountPercentage);

Ưu điểm:

Không load 50.000 entity lên RAM.
Chỉ chạy một câu SQL UPDATE.
Tốc độ nhanh hơn.
Phù hợp với cập nhật hàng loạt.

Nhược điểm:

Bỏ qua Dirty Checking.
Persistence Context có thể chứa dữ liệu cũ nếu trước đó đã load Product.
Cần dùng transaction rõ ràng.

---

# Phần B - So sánh và lựa chọn

```md
# So sánh hai giải pháp

| Tiêu chí | Giải pháp 1: Load List + saveAll | Giải pháp 2: JPQL UPDATE |
|---|---|---|
| RAM | Tốn nhiều RAM vì load 50.000 entity | Ít tốn RAM vì update trực tiếp DB |
| Performance | Chậm hơn | Nhanh hơn |
| Số SQL sinh ra | Có thể nhiều câu SELECT/UPDATE | Thường chỉ 1 câu UPDATE |
| Dirty Checking | Có hỗ trợ | Không dùng Dirty Checking |
| Persistence Context | Dữ liệu trong context được quản lý | Có nguy cơ dữ liệu cache cũ |
| Dễ viết logic riêng từng sản phẩm | Tốt hơn | Hạn chế hơn |
| Phù hợp dữ liệu lớn | Không tối ưu | Rất phù hợp |

## Lựa chọn

Với số lượng khoảng 50.000 sản phẩm, nên chọn Giải pháp 2: dùng JPQL UPDATE với @Modifying và @Query.

Lý do:

- Không cần đưa toàn bộ sản phẩm lên RAM.
- Tốc độ nhanh hơn.
- Giảm số lượng SQL.
- Phù hợp với nghiệp vụ cập nhật hàng loạt trong chiến dịch Black Friday.
Phần C - Thiết kế luồng logic
# Luồng xử lý tại ProductService

1. Controller nhận categoryName và discountPercentage từ form.
2. Controller gọi ProductService.
3. Service kiểm tra categoryName:
   - Nếu null hoặc rỗng thì báo lỗi.
4. Service kiểm tra discountPercentage:
   - Nếu null thì báo lỗi.
   - Nếu nhỏ hơn 0 thì báo lỗi.
   - Nếu lớn hơn 100 thì báo lỗi.
5. Nếu dữ liệu hợp lệ, Service gọi Repository để UPDATE trực tiếp database.
6. Repository trả về số dòng bị ảnh hưởng.
7. Service kiểm tra số dòng cập nhật:
   - Nếu bằng 0 thì báo lỗi: Không tìm thấy sản phẩm nào để cập nhật.
   - Nếu lớn hơn 0 thì trả về số lượng sản phẩm đã cập nhật.
8. Controller nhận kết quả và hiển thị thông báo cho Admin.