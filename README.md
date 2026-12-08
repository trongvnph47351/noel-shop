# 🎄 Noel Shop

Website bán đồ Giáng sinh viết bằng Java thuần (JDK 17+), không cần Maven hay thư viện ngoài.

## Chạy

```
run.bat          (Windows: nhấp đúp, hoặc gõ trong terminal)
./run.sh         (macOS / Linux)
```

- Cửa hàng: http://localhost:8080
- Trang quản trị: http://localhost:8080/admin (mật khẩu mặc định `admin123`)

Đổi cổng: `run.bat 9000`.

## Đổi mật khẩu quản trị

Đặt biến môi trường `NOEL_ADMIN_PASSWORD` trước khi chạy:

```
set NOEL_ADMIN_PASSWORD=matkhaucuaban
run.bat
```

## Quy trình xử lý đơn hàng

1. Khách đặt hàng, đơn ở trạng thái **Chờ xác nhận** và tồn kho tự trừ.
2. Trang quản trị tự kiểm tra mỗi 15 giây; khi có đơn mới sẽ hiện thanh báo màu vàng.
3. Gọi điện cho khách (bấm vào số điện thoại trong đơn), rồi bấm **Xác nhận đơn**.
4. Khi giao cho shipper bấm **Bắt đầu giao hàng**; giao xong bấm **Đánh dấu đã giao**.
5. Nếu khách không nhận, bấm **Hủy đơn**: hàng được cộng lại vào kho.

Khách tự xem tiến trình đơn ở trang **Tra cứu đơn** bằng mã đơn và số điện thoại,
và tự hủy được khi đơn còn ở trạng thái Chờ xác nhận.

## Quản lý sản phẩm

Vào **Quản trị → Sản phẩm và tồn kho**:

- **Thêm sản phẩm**: nhập tên, danh mục (chọn có sẵn hoặc gõ tên mới để tạo danh mục mới),
  giá bán, giá gốc (nếu đang giảm giá), tồn kho, mô tả và chọn ảnh (JPG/PNG/WebP, tối đa 5 MB).
  Sản phẩm mới hiện ngay trên cửa hàng, có nhãn "Mới" và nằm trong mục "Hàng mới về" 30 ngày.
- **Sửa**: đổi thông tin, giá hoặc ảnh. Đơn hàng cũ vẫn giữ tên và giá lúc khách đặt.
- **Ẩn / Hiện lại**: ẩn sản phẩm khỏi cửa hàng mà không mất lịch sử đơn hàng.
  Bỏ chọn "Hiển thị trên cửa hàng" khi thêm để lưu nháp.

## Dữ liệu

Sản phẩm, tồn kho và đơn hàng lưu trong thư mục `data/` (`products.txt`, `orders.txt`), nên tắt server không bị mất.
Xóa thư mục `data/` (khi server đang tắt) để bắt đầu lại từ đầu.

## Cấu trúc

| File | Vai trò |
|---|---|
| `src/noel/Main.java` | Khởi động server, định tuyến, đăng nhập quản trị |
| `src/noel/Store.java` | Sản phẩm, mã giảm giá, tính tiền, xử lý và lưu sản phẩm, đơn hàng |
| `src/noel/Pages.java` | Giao diện phía khách hàng |
| `src/noel/AdminPages.java` | Giao diện quản trị |
| `src/noel/Order.java`, `OrderStatus.java`, `Product.java` | Mô hình dữ liệu |
| `src/noel/Session.java` | Phiên khách hàng qua cookie (giỏ hàng, đăng nhập quản trị) |
| `public/style.css`, `shop.js`, `admin.js` | Giao diện và tương tác |

Lần chạy đầu tiên, 18 sản phẩm mẫu trong `Store.seedProducts()` được ghi ra `data/products.txt`; từ đó sản phẩm được quản lý trên trang quản trị.

## Ảnh sản phẩm

Ảnh của sản phẩm số N nằm ở `public/img/pN.jpg` (ví dụ sản phẩm 1 là `p1.jpg`).
Cách dễ nhất để thay ảnh là bấm **Sửa → Đổi ảnh** trong trang quản trị; ảnh tải lên được lưu thành `public/img/u…`.
Nên dùng ảnh dọc tỉ lệ 4:5, rộng khoảng 800–1000px.

Ảnh hiện tại lấy từ Wikimedia Commons và Openverse theo giấy phép tự do; tác giả và giấy phép
của từng ảnh ghi trong `public/img/credits.tsv` và hiện ở trang `/credits`.
Khi thay bằng ảnh tự chụp, hãy xóa dòng tương ứng trong `credits.tsv`.
