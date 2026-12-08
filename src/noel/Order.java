package noel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Đơn hàng đã đặt. Trạng thái thay đổi khi quản trị viên xử lý đơn. */
public class Order {

    /**
     * Một dòng trong giỏ hàng / đơn hàng. Tên và giá được chụp lại lúc đặt,
     * nên sửa sản phẩm sau này không làm thay đổi đơn cũ.
     */
    public record Line(Product product, String name, long price, int qty) {
        public Line(Product product, int qty) { this(product, product.name, product.price, qty); }

        public long total() { return price * qty; }
    }

    /** Bảng tính tiền cho một giỏ hàng. */
    public record Quote(List<Line> lines, long subtotal, String coupon, long discount,
                        long shipping, long total) {
        public int itemCount() { return lines.stream().mapToInt(Line::qty).sum(); }
    }

    /** Một lần đổi trạng thái. */
    public record Event(OrderStatus status, LocalDateTime at) {}

    private final int id;
    private final String name, phone, address, note;
    private final Quote quote;
    private final LocalDateTime createdAt;
    private OrderStatus status;
    private final List<Event> history = new ArrayList<>();

    Order(int id, String name, String phone, String address, String note, Quote quote,
          LocalDateTime createdAt, List<Event> history) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.note = note;
        this.quote = quote;
        this.createdAt = createdAt;
        this.history.addAll(history);
        this.status = history.get(history.size() - 1).status();
    }

    public int id() { return id; }
    public String name() { return name; }
    public String phone() { return phone; }
    public String address() { return address; }
    public String note() { return note; }
    public Quote quote() { return quote; }
    public LocalDateTime createdAt() { return createdAt; }

    public synchronized OrderStatus status() { return status; }

    public synchronized List<Event> history() { return List.copyOf(history); }

    synchronized void setStatus(OrderStatus s) {
        status = s;
        history.add(new Event(s, LocalDateTime.now()));
    }
}
