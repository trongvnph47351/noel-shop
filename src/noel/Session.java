package noel;

import com.sun.net.httpserver.HttpExchange;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Phiên làm việc của một khách (nhận diện bằng cookie SID): giỏ hàng, mã giảm giá, thông báo. */
public class Session {
    private static final Map<String, Session> ALL = new ConcurrentHashMap<>();

    public final Map<Integer, Integer> cart = new LinkedHashMap<>();
    public String coupon;
    public Map<String, String> lastForm = Map.of();
    public boolean admin;
    /** Dữ liệu biểu mẫu sản phẩm vừa nhập lỗi, để hiện lại cho quản trị viên. */
    public Map<String, String> adminForm = Map.of();
    /** Mã các đơn khách đã đặt trong phiên này (được xem trang "đặt hàng thành công"). */
    public final java.util.Set<Integer> myOrders = new java.util.HashSet<>();
    private String flash;
    private boolean flashError;

    public static Session of(HttpExchange ex) {
        String cookie = ex.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String part : cookie.split(";")) {
                String p = part.trim();
                if (p.startsWith("SID=")) {
                    Session s = ALL.get(p.substring(4));
                    if (s != null) return s;
                }
            }
        }
        String id = UUID.randomUUID().toString();
        Session s = new Session();
        ALL.put(id, s);
        ex.getResponseHeaders().add("Set-Cookie", "SID=" + id + "; Path=/; HttpOnly; SameSite=Lax");
        return s;
    }

    public synchronized void flash(String msg, boolean error) {
        flash = msg;
        flashError = error;
    }

    /** Lấy thông báo (một lần) dưới dạng HTML, rồi xóa. */
    public synchronized String takeFlashHtml() {
        if (flash == null) return "";
        String html = "<div class=\"flash" + (flashError ? " error" : "") + "\">" + Http.esc(flash) + "</div>";
        flash = null;
        return html;
    }

    public synchronized int cartCount() {
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }
}
