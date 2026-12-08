package noel;

/** Các trạng thái của một đơn hàng, theo đúng thứ tự xử lý. */
public enum OrderStatus {
    PENDING("Chờ xác nhận"),
    CONFIRMED("Đã xác nhận"),
    SHIPPING("Đang giao"),
    DONE("Đã giao"),
    CANCELLED("Đã hủy");

    public final String label;

    OrderStatus(String label) { this.label = label; }

    /** Bước tiếp theo trong quy trình, hoặc null nếu đơn đã kết thúc. */
    public OrderStatus next() {
        return switch (this) {
            case PENDING -> CONFIRMED;
            case CONFIRMED -> SHIPPING;
            case SHIPPING -> DONE;
            default -> null;
        };
    }

    /** Tên nút để chuyển sang bước tiếp theo. */
    public String nextAction() {
        return switch (this) {
            case PENDING -> "Xác nhận đơn";
            case CONFIRMED -> "Bắt đầu giao hàng";
            case SHIPPING -> "Đánh dấu đã giao";
            default -> null;
        };
    }

    public boolean isOpen() { return this != DONE && this != CANCELLED; }

    public static OrderStatus parse(String s) {
        if (s == null) return null;
        try {
            return valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
