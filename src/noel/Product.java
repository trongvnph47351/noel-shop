package noel;

import java.time.LocalDate;

/**
 * Một sản phẩm trong cửa hàng. Quản trị viên sửa được thông tin, ảnh và ẩn/hiện sản phẩm;
 * tồn kho thay đổi khi có đơn hàng.
 */
public class Product {
    /** Màu nền hiện trong lúc ảnh đang tải, xoay vòng cho sản phẩm mới. */
    static final String[] COLORS = {"#2f7d55", "#c1121f", "#d4a72c", "#3f7cb5", "#9a6338", "#6a5acd"};

    public final int id;
    public volatile String name;
    public volatile String category;
    public volatile long price;
    public volatile long oldPrice;      // 0 nếu không giảm giá
    public volatile String color;
    public volatile String description;
    /** Tên file ảnh trong public/img/, hoặc rỗng nếu chưa có ảnh. */
    public volatile String imageFile;
    /** false = đã ẩn: khách không thấy và không mua được. */
    public volatile boolean visible = true;
    /** Ngày quản trị viên thêm sản phẩm (null với sản phẩm có sẵn từ đầu). */
    public volatile LocalDate addedOn;
    private int stock;

    public Product(int id, String name, String category, long price, long oldPrice,
                   String color, String description, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.oldPrice = oldPrice;
        this.color = color;
        this.description = description;
        this.stock = stock;
        this.imageFile = "p" + id + ".jpg";
    }

    /** Đường dẫn ảnh để hiển thị; ảnh mặc định nếu chưa có. */
    public String image() {
        String f = imageFile;
        return f == null || f.isBlank() ? "/static/no-image.svg" : "/static/img/" + f;
    }

    /** Sản phẩm thêm trong 30 ngày gần đây được gắn nhãn "Mới". */
    public boolean isNew() {
        LocalDate d = addedOn;
        return d != null && !d.isBefore(LocalDate.now().minusDays(30));
    }

    public synchronized int getStock() { return stock; }

    synchronized void take(int qty) { stock -= qty; }

    synchronized void setStock(int qty) { stock = Math.max(0, qty); }

    public int discountPercent() {
        long p = price, o = oldPrice;
        return o > p ? (int) Math.round(100.0 * (o - p) / o) : 0;
    }
}
