# Phân tích nghiệp vụ quản lý tồn kho sản phẩm

# 1. Bối cảnh

Hệ thống quản lý kho của siêu thị cần cập nhật số lượng tồn kho khi:

- nhập thêm hàng
- bán hàng
- hoàn hàng

Tuy nhiên hiện tại hệ thống đang gặp các vấn đề:

- tồn kho bị âm
- cập nhật cho sản phẩm không tồn tại
- dữ liệu thay đổi nhưng không lưu vào database

Điều này gây ra:

- overselling (bán vượt số lượng tồn kho)
- sai lệch dữ liệu kho
- dữ liệu hệ thống không đồng bộ

---

# 2. Quy tắc nghiệp vụ

| Quy tắc | Mô tả |
|---|---|
| Không cho phép tồn kho âm | Stock phải >= 0 |
| Sản phẩm phải tồn tại | Chỉ cập nhật sản phẩm có trong hệ thống |
| Mọi thay đổi phải lưu database | Sau khi cập nhật phải gọi save |

---

# 3. Phân tích mã nguồn hiện tại

## Mã nguồn

```java
public int updateStock(String productId, int quantityChange) {

    Optional<Product> productOpt =
            productRepository.findById(productId);

    if (productOpt.isEmpty()) {
        throw new IllegalArgumentException(
                "Product not found with ID: "
                        + productId);
    }

    Product product = productOpt.get();

    int currentStock =
            product.getStockQuantity();

    int newStock =
            currentStock + quantityChange;

    if (newStock < 0) {

        throw new IllegalStateException(
                "Resulting stock would be negative");
    }

    product.setStockQuantity(newStock);

    // productRepository.save(product);

    return newStock;
}
```

---

# 4. Phân tích lỗi logic

## 4.1 Lỗi thứ nhất: Sai loại Exception

### Đoạn code lỗi

```java
throw new IllegalStateException(
        "Resulting stock would be negative");
```

---

## Vấn đề

Theo nghiệp vụ:

- người dùng không được phép trừ vượt quá số lượng tồn kho

Đây là lỗi:
- dữ liệu đầu vào không hợp lệ
- không phải lỗi trạng thái hệ thống

---

## Sai ở đâu?

Code đang dùng:

```java
IllegalStateException
```

Trong khi hợp lý hơn phải là:

```java
IllegalArgumentException
```

---

## Ví dụ

### Tồn kho hiện tại

```java
5
```

### Người dùng muốn trừ

```java
-10
```

### Kết quả

```java
5 + (-10) = -5
```

→ tồn kho âm  
→ không hợp lệ theo nghiệp vụ.

---

# 4.2 Lỗi thứ hai: Không lưu dữ liệu vào database

## Đoạn code lỗi

```java
// productRepository.save(product);
```

---

## Vấn đề

Sau khi cập nhật tồn kho:

```java
product.setStockQuantity(newStock);
```

hệ thống:
- chỉ thay đổi object trong RAM
- không ghi xuống database

---

## Hậu quả

Sau khi chương trình kết thúc:
- dữ liệu bị mất
- database vẫn giữ số lượng cũ

---

## Ví dụ

### Tồn kho ban đầu

```java
10
```

### Sau khi bán 2 sản phẩm

```java
8
```

Nhưng nếu không gọi save:
- database vẫn là 10
- hệ thống bị sai tồn kho

---

# 5. Tổng kết lỗi logic

| STT | Lỗi |
|---|---|
| 1 | Dùng sai loại Exception |
| 2 | Không gọi save để lưu database |

---

# 6. Kết luận

Sau khi phân tích có thể thấy:

- hệ thống chưa xử lý đúng lỗi nghiệp vụ
- dữ liệu tồn kho chưa được lưu chính xác
- dễ gây sai lệch kho và overselling

Cần:
- đổi sang IllegalArgumentException
- gọi productRepository.save(product)

để đảm bảo đúng nghiệp vụ quản lý tồn kho.