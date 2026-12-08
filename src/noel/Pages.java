package noel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static noel.Http.esc;
import static noel.Http.money;
import static noel.Http.url;

/** HTML cho các trang của khách hàng. */
public class Pages {
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm, dd/MM/yyyy");

    static final String ICON_SEARCH = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"11\" cy=\"11\" r=\"7\"/><path d=\"m20 20-3.5-3.5\"/></svg>";
    static final String ICON_BAG = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M5 8h14l-1.2 12H6.2z\"/><path d=\"M9 8V6a3 3 0 0 1 6 0v2\"/></svg>";
    static final String ICON_TRUCK = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M3 6h11v10H3zM14 10h4l3 3v3h-7\"/><circle cx=\"7\" cy=\"17.5\" r=\"1.8\"/><circle cx=\"17\" cy=\"17.5\" r=\"1.8\"/></svg>";
    static final String ICON_CASH = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><rect x=\"3\" y=\"6\" width=\"18\" height=\"12\" rx=\"2\"/><circle cx=\"12\" cy=\"12\" r=\"2.5\"/></svg>";
    static final String ICON_GIFT = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><rect x=\"4\" y=\"9\" width=\"16\" height=\"11\" rx=\"1\"/><path d=\"M3 9h18M12 9v11M12 9c-2-4-6-4-6-1.5S10 9 12 9c2 0 6 1 6-1.5S14 5 12 9\"/></svg>";
    /** Biểu tượng cây thông dùng cho logo. */
    static final String BRAND_MARK = "<span class=\"brand-mark\" aria-hidden=\"true\"><svg viewBox=\"0 0 24 24\">"
            + "<path class=\"tree\" d=\"M12 2.5 7.2 9h2.6L6 14.2h3L5 20h14l-4-5.8h3L14.2 9h2.6z\"/>"
            + "<path class=\"trunk\" d=\"M10.8 20h2.4v2.2h-2.4z\"/></svg></span>";
    static final String ICON_SLED = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M5 8h14l-1.2 9H6.2z\"/><path d=\"M9 8V6a3 3 0 0 1 6 0v2\"/><path d=\"M9.5 12.5h5\"/></svg>";
    static final String ICON_COMPASS = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"m15.5 8.5-2 5-5 2 2-5z\"/></svg>";
    static final String ICON_CHECK = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"m5 12.5 4.5 4.5L19 7.5\"/></svg>";

    private final Store store;

    public Pages(Store store) { this.store = store; }

    // ---------- Khung trang ----------

    static String head(String title) {
        return "<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + esc(title) + "</title>"
                + "<link rel=\"icon\" href=\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Cpath fill='%2312382b' d='M50 6 28 36h12L22 60h14L16 86h68L64 60h14L60 36h12z'/%3E%3Crect fill='%23c1121f' x='44' y='86' width='12' height='10'/%3E%3C/svg%3E\">"
                + "<link rel=\"preconnect\" href=\"https://fonts.googleapis.com\">"
                + "<link rel=\"preconnect\" href=\"https://fonts.gstatic.com\" crossorigin>"
                + "<link rel=\"stylesheet\" href=\"https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700"
                + "&family=Fraunces:opsz,wght@9..144,500;9..144,600;9..144,700&display=swap\">"
                + "<link rel=\"stylesheet\" href=\"/static/style.css\">"
                + "<script>document.documentElement.classList.add('js')</script></head>";
    }

    private String layout(Session s, String title, String activeCat, String query, String body) {
        int count = s.cartCount();
        StringBuilder nav = new StringBuilder();
        nav.append("<a href=\"/\"").append(activeCat == null ? " aria-current=\"page\"" : "").append(">Tất cả</a>");
        for (String c : store.categories()) {
            nav.append("<a href=\"/?cat=").append(url(c)).append("\"")
               .append(c.equals(activeCat) ? " aria-current=\"page\"" : "").append(">").append(esc(c)).append("</a>");
        }
        StringBuilder footCats = new StringBuilder();
        for (String c : store.categories()) {
            footCats.append("<li><a href=\"/?cat=").append(url(c)).append("\">").append(esc(c)).append("</a></li>");
        }
        return head(title + " | Noel Shop") + "<body class=\"shop\">"
                + "<a class=\"skip\" href=\"#main\">Bỏ qua đến nội dung chính</a>"
                + "<div class=\"announce\"><div class=\"wrap\">Miễn phí giao hàng cho đơn từ " + money(Store.FREE_SHIP_FROM)
                + ". Nhập mã <b>NOEL2026</b> khi thanh toán để giảm thêm 10%.</div></div>"
                + "<header class=\"site-header\"><div class=\"wrap header-main\">"
                + "<a class=\"brand\" href=\"/\">" + BRAND_MARK + "Noel Shop</a>"
                + "<form class=\"search\" action=\"/\" role=\"search\">"
                + "<input type=\"search\" name=\"q\" value=\"" + esc(query) + "\" placeholder=\"Tìm cây thông, đèn, quà tặng…\" aria-label=\"Tìm sản phẩm\">"
                + "<button aria-label=\"Tìm kiếm\">" + ICON_SEARCH + "</button></form>"
                + "<nav class=\"header-actions\" aria-label=\"Tài khoản\">"
                + "<a href=\"/tracking\">Tra cứu đơn</a>"
                + "<a class=\"cart-btn\" href=\"/cart\">" + ICON_BAG + "<span>Giỏ hàng</span>"
                + (count > 0 ? "<span class=\"count\" aria-label=\"" + count + " sản phẩm\">" + count + "</span>" : "")
                + "</a></nav></div>"
                + "<nav class=\"cat-nav\" aria-label=\"Danh mục\"><div class=\"wrap\">" + nav + "</div></nav></header>"
                + "<main id=\"main\">" + flash(s) + body + "</main>"
                + "<footer class=\"site-footer\"><div class=\"wrap footer-grid\">"
                + "<div><p class=\"brand\">" + BRAND_MARK + "Noel Shop</p>"
                + "<p>Đồ trang trí và quà Giáng sinh, giao tận nhà trên toàn quốc. Thanh toán khi nhận hàng.</p></div>"
                + "<div><h2>Danh mục</h2><ul>" + footCats + "</ul></div>"
                + "<div><h2>Hỗ trợ khách hàng</h2><ul><li><a href=\"/tracking\">Tra cứu đơn hàng</a></li>"
                + "<li><a href=\"/cart\">Giỏ hàng của bạn</a></li></ul>"
                + "<p class=\"fine\">Mã giảm giá đang áp dụng: NOEL2026 (giảm 10%), GIANGSINH (giảm 15%).</p></div>"
                + "</div><div class=\"wrap footer-bottom\"><span>© " + LocalDate.now().getYear() + " Noel Shop</span>"
                + "<a href=\"/credits\">Nguồn ảnh sản phẩm</a></div></footer>"
                + "<script src=\"/static/shop.js\" defer></script></body></html>";
    }

    private static String flash(Session s) {
        String f = s.takeFlashHtml();
        return f.isEmpty() ? "" : "<div class=\"wrap\">" + f + "</div>";
    }

    /** Khung ảnh sản phẩm. alt rỗng khi tên sản phẩm đã có ngay cạnh ảnh. */
    static String media(Product p, String cls, String alt) {
        return "<span class=\"" + cls + "\" style=\"--c:" + p.color + "\"><img src=\"" + p.image() + "\" alt=\"" + esc(alt)
                + "\" loading=\"lazy\" decoding=\"async\"></span>";
    }

    static String media(Product p, String cls) { return media(p, cls, ""); }

    private static String priceHtml(Product p) {
        return "<span class=\"now\">" + money(p.price) + "</span>"
                + (p.oldPrice > 0 ? "<s>" + money(p.oldPrice) + "</s>" : "");
    }

    private String card(Product p) {
        int stock = p.getStock();
        String action = stock > 0
                ? "<form method=\"post\" action=\"/cart/add\"><input type=\"hidden\" name=\"id\" value=\"" + p.id + "\">"
                  + "<button class=\"btn btn-outline btn-sm btn-block\">Thêm vào giỏ</button></form>"
                : "<button class=\"btn btn-outline btn-sm btn-block\" disabled>Hết hàng</button>";
        return "<article class=\"product\">"
                + "<a class=\"product-media\" href=\"/product?id=" + p.id + "\" style=\"--c:" + p.color + "\" tabindex=\"-1\" aria-hidden=\"true\">"
                + "<img src=\"" + p.image() + "\" alt=\"\" loading=\"lazy\" decoding=\"async\">"
                + (p.discountPercent() > 0 ? "<span class=\"sale-tag\">-" + p.discountPercent() + "%</span>" : "")
                + (p.isNew() ? "<span class=\"new-tag\">Mới</span>" : "")
                + "</a>"
                + "<p class=\"product-cat\">" + esc(p.category) + "</p>"
                + "<h3 class=\"product-name\"><a href=\"/product?id=" + p.id + "\">" + esc(p.name) + "</a></h3>"
                + "<p class=\"price\">" + priceHtml(p) + "</p>"
                + (stock > 0 && stock <= 10 ? "<p class=\"low-stock\">Chỉ còn " + stock + " sản phẩm</p>" : "")
                + action + "</article>";
    }

    private String grid(List<Product> list) {
        StringBuilder g = new StringBuilder("<div class=\"product-grid\">");
        list.forEach(p -> g.append(card(p)));
        return g.append("</div>").toString();
    }

    // ---------- Trang chủ / danh mục / tìm kiếm ----------

    public String home(Session s, String q, String cat, String sort) {
        boolean hasQuery = q != null && !q.isBlank();
        String activeCat = cat == null || cat.isBlank() ? null : cat;
        List<Product> list = store.search(q, activeCat, sort);

        String sortForm = "<form class=\"sort\" action=\"/\" method=\"get\">"
                + (hasQuery ? "<input type=\"hidden\" name=\"q\" value=\"" + esc(q) + "\">" : "")
                + (activeCat != null ? "<input type=\"hidden\" name=\"cat\" value=\"" + esc(activeCat) + "\">" : "")
                + "<label>Sắp xếp <select name=\"sort\" data-autosubmit>"
                + option("", "Mặc định", sort) + option("price-asc", "Giá thấp đến cao", sort)
                + option("price-desc", "Giá cao đến thấp", sort) + option("sale", "Giảm giá nhiều nhất", sort)
                + option("new", "Mới nhất", sort)
                + "</select></label><noscript><button class=\"btn btn-sm\">Áp dụng</button></noscript></form>";

        String results = list.isEmpty()
                ? "<div class=\"empty\"><p>Không có sản phẩm nào khớp với “" + esc(q) + "”.</p>"
                  + "<a class=\"btn\" href=\"/\">Xem tất cả sản phẩm</a></div>"
                : grid(list);

        if (hasQuery || activeCat != null) {
            String title = hasQuery ? "Kết quả cho “" + esc(q) + "”" : esc(activeCat);
            return layout(s, hasQuery ? "Tìm kiếm" : activeCat, activeCat, q,
                    "<div class=\"wrap page\"><nav class=\"crumbs\" aria-label=\"Đường dẫn\"><a href=\"/\">Trang chủ</a><span>/</span>"
                    + (hasQuery ? "Tìm kiếm" : esc(activeCat)) + "</nav>"
                    + "<div class=\"list-head\"><div><h1>" + title + "</h1><p class=\"muted\">" + list.size()
                    + " sản phẩm</p></div>" + sortForm + "</div>" + results + "</div>");
        }

        return layout(s, "Đồ trang trí Giáng sinh", null, q, hero()
                + "<div class=\"wrap\"><ul class=\"perks\">"
                + "<li>" + ICON_TRUCK + "<span><b>Giao hàng toàn quốc</b>Miễn phí cho đơn từ " + money(Store.FREE_SHIP_FROM) + "</span></li>"
                + "<li>" + ICON_CASH + "<span><b>Thanh toán khi nhận hàng</b>Kiểm tra hàng rồi mới trả tiền</span></li>"
                + "<li>" + ICON_GIFT + "<span><b>Gói quà miễn phí</b>Ghi chú khi đặt hàng, kèm thiệp chúc</span></li>"
                + "</ul>"
                + newArrivals()
                + "<section class=\"section\"><div class=\"section-head\"><h2>Đang giảm giá</h2>"
                + "<a href=\"/?sort=sale\">Xem tất cả ưu đãi</a></div>" + grid(store.onSale(4)) + "</section>"
                + "<section class=\"section\" id=\"san-pham\"><div class=\"section-head\"><h2>Tất cả sản phẩm</h2>"
                + sortForm + "</div>" + results + "</section></div>");
    }

    /** Khối "Hàng mới về" trên trang chủ, chỉ hiện khi có sản phẩm thêm trong 30 ngày qua. */
    private String newArrivals() {
        List<Product> fresh = store.search(null, null, "new").stream().filter(Product::isNew).limit(4).toList();
        if (fresh.isEmpty()) return "";
        return "<section class=\"section\"><div class=\"section-head\"><h2>Hàng mới về</h2>"
                + "<a href=\"/?sort=new\">Xem hàng mới</a></div>" + grid(fresh) + "</section>";
    }

    private static String option(String value, String label, String current) {
        boolean sel = value.equals(current == null ? "" : current);
        return "<option value=\"" + value + "\"" + (sel ? " selected" : "") + ">" + label + "</option>";
    }

    private String hero() {
        LocalDate today = LocalDate.now();
        LocalDate xmas = LocalDate.of(today.getYear(), 12, 25);
        if (today.isAfter(xmas)) xmas = xmas.plusYears(1);
        long days = ChronoUnit.DAYS.between(today, xmas);
        String ornament = days == 0
                ? "<span class=\"num small\">25/12</span><span class=\"unit\">Giáng sinh<br>vui vẻ!</span>"
                : "<span class=\"num\">" + days + "</span><span class=\"unit\">ngày nữa<br>là Giáng sinh</span>";
        String label = days == 0 ? "Hôm nay là Giáng sinh" : "Còn " + days + " ngày nữa là Giáng sinh";

        StringBuilder snow = new StringBuilder();
        for (int i = 0; i < 28; i++) {
            snow.append("<i style=\"left:").append((i * 37) % 100).append("%;animation-delay:-")
                .append((i * 7) % 14).append("s;animation-duration:").append(10 + (i * 5) % 9)
                .append("s;--s:").append(3 + (i * 3) % 5).append("px\"></i>");
        }
        return "<section class=\"hero\"><div class=\"snow\" aria-hidden=\"true\">" + snow + "</div>"
                + "<div class=\"wrap hero-inner\"><div class=\"hero-copy\">"
                + "<h1>Trang hoàng nhà cửa cho mùa Giáng sinh</h1>"
                + "<p>Cây thông, dây đèn, quả châu và quà tặng được giao tận nhà trên toàn quốc. "
                + "Đặt trước ngày 20/12 để kịp trang trí đêm Noel.</p>"
                + "<div class=\"hero-cta\"><a class=\"btn btn-gold\" href=\"/?cat=" + url("Cây thông") + "\">Chọn cây thông</a>"
                + "<a class=\"btn btn-ghost\" href=\"#san-pham\">Xem tất cả sản phẩm</a></div></div>"
                + "<div class=\"ornament\" role=\"img\" aria-label=\"" + label + "\">"
                + "<span class=\"ornament-cap\"></span><span class=\"ornament-ball\">" + ornament + "</span></div>"
                + "</div></section>";
    }

    // ---------- Chi tiết sản phẩm ----------

    public String product(Session s, Product p) {
        int stock = p.getStock();
        String stockText = stock == 0 ? "<p class=\"stock out\">Tạm hết hàng</p>"
                : stock <= 10 ? "<p class=\"stock low\">Chỉ còn " + stock + " sản phẩm</p>"
                : "<p class=\"stock\">" + ICON_CHECK + "Còn hàng</p>";
        String buy = stock > 0
                ? "<form class=\"buy\" method=\"post\" action=\"/cart/add\"><input type=\"hidden\" name=\"id\" value=\"" + p.id + "\">"
                  + stepper("qty", 1, 1, stock, "Số lượng")
                  + "<button class=\"btn btn-lg\">Thêm vào giỏ hàng</button></form>"
                : "<button class=\"btn btn-lg\" disabled>Tạm hết hàng</button>";

        List<Product> related = store.visibleProducts().stream()
                .filter(o -> o.category.equals(p.category) && o.id != p.id).limit(4).toList();

        return layout(s, p.name, p.category, null, "<div class=\"wrap page\">"
                + "<nav class=\"crumbs\" aria-label=\"Đường dẫn\"><a href=\"/\">Trang chủ</a><span>/</span>"
                + "<a href=\"/?cat=" + url(p.category) + "\">" + esc(p.category) + "</a><span>/</span>" + esc(p.name) + "</nav>"
                + "<section class=\"detail\">" + media(p, "detail-media", p.name)
                + "<div class=\"detail-info\"><a class=\"product-cat\" href=\"/?cat=" + url(p.category) + "\">" + esc(p.category) + "</a>"
                + "<h1>" + esc(p.name) + "</h1>"
                + "<p class=\"price price-lg\">" + priceHtml(p)
                + (p.discountPercent() > 0 ? "<span class=\"sale-tag inline\">-" + p.discountPercent() + "%</span>" : "") + "</p>"
                + stockText + "<p class=\"desc\">" + esc(p.description) + "</p>" + buy
                + "<ul class=\"assurances\">"
                + "<li>" + ICON_TRUCK + "Miễn phí giao hàng cho đơn từ " + money(Store.FREE_SHIP_FROM) + "</li>"
                + "<li>" + ICON_CASH + "Thanh toán khi nhận hàng</li>"
                + "<li>" + ICON_GIFT + "Gói quà miễn phí khi bạn ghi chú lúc đặt hàng</li></ul>"
                + "</div></section>"
                + (related.isEmpty() ? "" : "<section class=\"section\"><div class=\"section-head\"><h2>Cùng danh mục "
                + esc(p.category).toLowerCase() + "</h2></div>" + grid(related) + "</section>")
                + "</div>");
    }

    static String stepper(String name, int value, int min, int max, String label) {
        return "<div class=\"stepper\" role=\"group\" aria-label=\"" + label + "\">"
                + "<button type=\"button\" data-step=\"-1\" aria-label=\"Giảm\">−</button>"
                + "<input type=\"number\" name=\"" + name + "\" value=\"" + value + "\" min=\"" + min + "\" max=\"" + max
                + "\" inputmode=\"numeric\" aria-label=\"" + label + "\">"
                + "<button type=\"button\" data-step=\"1\" aria-label=\"Tăng\">+</button></div>";
    }

    // ---------- Giỏ hàng ----------

    private static String summary(Order.Quote q) {
        return "<dl class=\"summary\">"
                + "<div><dt>Tạm tính (" + q.itemCount() + " sản phẩm)</dt><dd>" + money(q.subtotal()) + "</dd></div>"
                + (q.discount() > 0 ? "<div class=\"discount\"><dt>Mã " + esc(q.coupon()) + "</dt><dd>−" + money(q.discount()) + "</dd></div>" : "")
                + "<div><dt>Phí giao hàng</dt><dd>" + (q.shipping() == 0 ? "Miễn phí" : money(q.shipping())) + "</dd></div>"
                + "<div class=\"total\"><dt>Tổng cộng</dt><dd>" + money(q.total()) + "</dd></div></dl>";
    }

    public String cart(Session s) {
        Order.Quote q = store.quote(s.cart, s.coupon);
        if (q.lines().isEmpty()) {
            return layout(s, "Giỏ hàng", null, null, "<div class=\"wrap page\"><div class=\"empty big\">"
                    + "<span class=\"empty-icon\">" + ICON_SLED + "</span><h1>Giỏ hàng đang trống</h1>"
                    + "<p>Chọn vài món đồ trang trí rồi quay lại đây để đặt hàng.</p>"
                    + "<a class=\"btn btn-lg\" href=\"/\">Xem sản phẩm</a></div></div>");
        }
        StringBuilder rows = new StringBuilder();
        for (Order.Line l : q.lines()) {
            Product p = l.product();
            rows.append("<li class=\"line\">").append(media(p, "line-media"))
                .append("<div class=\"line-info\"><a class=\"line-name\" href=\"/product?id=").append(p.id).append("\">")
                .append(esc(p.name)).append("</a><span class=\"muted\">").append(money(p.price)).append(" / sản phẩm</span>")
                .append("<form method=\"post\" action=\"/cart/update\"><input type=\"hidden\" name=\"id\" value=\"").append(p.id)
                .append("\"><input type=\"hidden\" name=\"qty\" value=\"0\"><button class=\"text-btn\">Xóa</button></form></div>")
                .append("<form class=\"line-qty\" method=\"post\" action=\"/cart/update\" data-autosubmit>")
                .append("<input type=\"hidden\" name=\"id\" value=\"").append(p.id).append("\">")
                .append(stepper("qty", l.qty(), 1, Math.max(p.getStock(), l.qty()), "Số lượng " + esc(p.name)))
                .append("<button class=\"text-btn no-js-only\">Cập nhật</button></form>")
                .append("<b class=\"line-total\">").append(money(l.total())).append("</b></li>");
        }
        long afterDiscount = q.subtotal() - q.discount();
        long missing = Store.FREE_SHIP_FROM - afterDiscount;
        int pct = (int) Math.min(100, afterDiscount * 100 / Store.FREE_SHIP_FROM);
        String ship = "<div class=\"ship-progress\"><p>" + (missing > 0
                ? "Mua thêm <b>" + money(missing) + "</b> để được miễn phí giao hàng."
                : "Đơn hàng của bạn được <b>miễn phí giao hàng</b>.")
                + "</p><div class=\"bar\"><span style=\"width:" + pct + "%\"></span></div></div>";

        return layout(s, "Giỏ hàng", null, null, "<div class=\"wrap page\"><h1 class=\"page-title\">Giỏ hàng</h1>"
                + "<div class=\"checkout-grid\"><div>" + ship + "<ul class=\"lines\">" + rows + "</ul>"
                + "<a class=\"back-link\" href=\"/\">Tiếp tục mua sắm</a></div>"
                + "<aside class=\"order-box\"><h2>Tóm tắt đơn hàng</h2>"
                + "<form method=\"post\" action=\"/cart/coupon\" class=\"coupon\"><label for=\"coupon\">Mã giảm giá</label>"
                + "<div class=\"coupon-row\"><input id=\"coupon\" name=\"code\" placeholder=\"Ví dụ: NOEL2026\" value=\"" + esc(s.coupon) + "\">"
                + "<button class=\"btn btn-outline btn-sm\">" + (s.coupon == null ? "Áp dụng" : "Đổi mã") + "</button></div></form>"
                + summary(q) + "<a class=\"btn btn-lg btn-block\" href=\"/checkout\">Đặt hàng</a></aside></div></div>");
    }

    // ---------- Đặt hàng ----------

    private static String steps(int current) {
        String[] names = {"Giỏ hàng", "Thông tin giao hàng", "Hoàn tất"};
        StringBuilder b = new StringBuilder("<ol class=\"steps\">");
        for (int i = 0; i < names.length; i++) {
            b.append("<li class=\"").append(i < current ? "done" : i == current ? "current" : "").append("\"")
             .append(i == current ? " aria-current=\"step\"" : "").append("><span>").append(i + 1).append("</span>")
             .append(names[i]).append("</li>");
        }
        return b.append("</ol>").toString();
    }

    private static String itemList(Order.Quote q) {
        StringBuilder b = new StringBuilder("<ul class=\"mini-lines\">");
        for (Order.Line l : q.lines()) {
            b.append("<li>").append(media(l.product(), "mini-media")).append("<span>").append(esc(l.name()))
             .append("<small>Số lượng: ").append(l.qty()).append("</small></span><b>").append(money(l.total())).append("</b></li>");
        }
        return b.append("</ul>").toString();
    }

    public String checkout(Session s) {
        Order.Quote q = store.quote(s.cart, s.coupon);
        Map<String, String> f = s.lastForm;
        return layout(s, "Đặt hàng", null, null, "<div class=\"wrap page\">" + steps(1)
                + "<div class=\"checkout-grid\"><form class=\"form\" method=\"post\" action=\"/checkout\">"
                + "<h1 class=\"page-title\">Thông tin giao hàng</h1>"
                + field("name", "Họ và tên người nhận", "<input id=\"name\" name=\"name\" required autocomplete=\"name\" value=\"" + esc(f.get("name")) + "\">", null)
                + field("phone", "Số điện thoại", "<input id=\"phone\" name=\"phone\" required type=\"tel\" autocomplete=\"tel\" inputmode=\"tel\" "
                        + "pattern=\"0[0-9 .\\-]{9,13}\" value=\"" + esc(f.get("phone")) + "\">",
                        "Chúng tôi sẽ gọi số này để xác nhận đơn.")
                + field("address", "Địa chỉ nhận hàng", "<textarea id=\"address\" name=\"address\" required rows=\"3\" autocomplete=\"street-address\" "
                        + "placeholder=\"Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố\">" + esc(f.get("address")) + "</textarea>", null)
                + field("note", "Ghi chú <span class=\"muted\">(không bắt buộc)</span>", "<textarea id=\"note\" name=\"note\" rows=\"2\" "
                        + "placeholder=\"Ví dụ: gói quà, viết thiệp, giao giờ hành chính\">" + esc(f.get("note")) + "</textarea>", null)
                + "<div class=\"pay-method\">" + ICON_CASH + "<div><b>Thanh toán khi nhận hàng (COD)</b>"
                + "<span>Bạn trả tiền mặt cho nhân viên giao hàng sau khi kiểm tra hàng.</span></div></div>"
                + "<button class=\"btn btn-lg btn-block\">Xác nhận đặt hàng " + money(q.total()) + "</button></form>"
                + "<aside class=\"order-box\"><div class=\"section-head\"><h2>Đơn hàng của bạn</h2><a href=\"/cart\">Sửa</a></div>"
                + itemList(q) + summary(q) + "</aside></div></div>");
    }

    private static String field(String id, String label, String control, String hint) {
        return "<div class=\"field\"><label for=\"" + id + "\">" + label + "</label>" + control
                + (hint == null ? "" : "<p class=\"hint\">" + hint + "</p>") + "</div>";
    }

    public String order(Session s, Order o) {
        String trackUrl = "/tracking?id=" + o.id() + "&phone=" + url(o.phone());
        return layout(s, "Đặt hàng thành công", null, null, "<div class=\"wrap page\">" + steps(2)
                + "<section class=\"success\"><span class=\"success-icon\">" + ICON_CHECK + "</span>"
                + "<h1>Đặt hàng thành công</h1>"
                + "<p>Mã đơn hàng của bạn là <b>#" + o.id() + "</b>. Chúng tôi sẽ gọi cho bạn qua số <b>" + esc(o.phone())
                + "</b> để xác nhận trước khi giao.</p>"
                + "<div class=\"success-actions\"><a class=\"btn btn-lg\" href=\"" + trackUrl + "\">Theo dõi đơn hàng</a>"
                + "<a class=\"btn btn-outline btn-lg\" href=\"/\">Tiếp tục mua sắm</a></div></section>"
                + "<section class=\"order-box narrow\"><h2>Chi tiết đơn #" + o.id() + "</h2>"
                + "<dl class=\"info\"><div><dt>Người nhận</dt><dd>" + esc(o.name()) + "</dd></div>"
                + "<div><dt>Giao đến</dt><dd>" + esc(o.address()) + "</dd></div>"
                + (o.note().isBlank() ? "" : "<div><dt>Ghi chú</dt><dd>" + esc(o.note()) + "</dd></div>")
                + "</dl>" + itemList(o.quote()) + summary(o.quote()) + "</section></div>");
    }

    // ---------- Tra cứu đơn hàng ----------

    public String tracking(Session s, String idText, String phone, Order o) {
        boolean searched = idText != null && !idText.isBlank();
        String form = "<form class=\"track-form\" action=\"/tracking\" method=\"get\">"
                + "<div class=\"field\"><label for=\"tid\">Mã đơn hàng</label><input id=\"tid\" name=\"id\" required "
                + "inputmode=\"numeric\" placeholder=\"Ví dụ: 1001\" value=\"" + esc(idText == null ? "" : idText.replace("#", "")) + "\"></div>"
                + "<div class=\"field\"><label for=\"tphone\">Số điện thoại đặt hàng</label><input id=\"tphone\" name=\"phone\" "
                + "type=\"tel\" required value=\"" + esc(phone) + "\"></div>"
                + "<button class=\"btn\">Tra cứu</button></form>";

        String result = "";
        if (searched && o == null) {
            result = "<div class=\"flash error\">Không tìm thấy đơn hàng. Kiểm tra lại mã đơn và số điện thoại đã dùng khi đặt hàng.</div>";
        } else if (o != null) {
            result = "<section class=\"order-box track-result\"><div class=\"section-head\"><h2>Đơn hàng #" + o.id() + "</h2>"
                    + "<span class=\"muted\">Đặt lúc " + o.createdAt().format(TIME) + "</span></div>"
                    + progress(o)
                    + "<dl class=\"info\"><div><dt>Người nhận</dt><dd>" + esc(o.name()) + "</dd></div>"
                    + "<div><dt>Giao đến</dt><dd>" + esc(o.address()) + "</dd></div></dl>"
                    + itemList(o.quote()) + summary(o.quote())
                    + (o.status() == OrderStatus.PENDING
                       ? "<form method=\"post\" action=\"/tracking/cancel\" data-confirm=\"Bạn chắc chắn muốn hủy đơn #" + o.id() + "?\">"
                         + "<input type=\"hidden\" name=\"id\" value=\"" + o.id() + "\"><input type=\"hidden\" name=\"phone\" value=\""
                         + esc(o.phone()) + "\"><button class=\"text-btn danger\">Hủy đơn hàng</button>"
                         + "<p class=\"hint\">Bạn chỉ hủy được khi đơn chưa được xác nhận.</p></form>"
                       : "")
                    + "</section>";
        }
        return layout(s, "Tra cứu đơn hàng", null, null, "<div class=\"wrap page narrow-page\">"
                + "<h1 class=\"page-title\">Tra cứu đơn hàng</h1>"
                + "<p class=\"muted\">Nhập mã đơn hàng và số điện thoại bạn đã dùng khi đặt hàng.</p>"
                + form + result + "</div>");
    }

    /** Thanh tiến trình trạng thái đơn hàng. */
    static String progress(Order o) {
        if (o.status() == OrderStatus.CANCELLED) {
            return "<p class=\"cancelled-note\">Đơn hàng này đã bị hủy.</p>";
        }
        OrderStatus[] flow = {OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.SHIPPING, OrderStatus.DONE};
        int cur = o.status().ordinal();
        StringBuilder b = new StringBuilder("<ol class=\"progress\">");
        for (OrderStatus st : flow) {
            String when = o.history().stream().filter(e -> e.status() == st).map(e -> e.at().format(TIME))
                    .reduce((a, c) -> c).orElse("");
            b.append("<li class=\"").append(st.ordinal() < cur ? "done" : st.ordinal() == cur ? "current" : "").append("\">")
             .append("<span class=\"dot\"></span><b>").append(st.label).append("</b>")
             .append(when.isEmpty() ? "" : "<small>" + when + "</small>").append("</li>");
        }
        return b.append("</ol>").toString();
    }

    // ---------- Nguồn ảnh ----------

    /** Ghi công tác giả ảnh sản phẩm, theo yêu cầu của các giấy phép Creative Commons. */
    public String credits(Session s) {
        StringBuilder rows = new StringBuilder();
        try {
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of("public/img/credits.tsv"),
                    java.nio.charset.StandardCharsets.UTF_8)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.split("	", -1);
                if (f.length < 6) continue;
                Product p = store.product(Http.toInt(f[0], -1));
                // Chỉ ghi nguồn cho ảnh gốc; ảnh do quản trị viên tải lên không cần.
                if (p == null || !p.visible || !("p" + p.id + ".jpg").equals(p.imageFile)) continue;
                String license = f[4].isBlank() ? esc(f[3]) : "<a href=\"" + esc(f[4]) + "\" rel=\"noopener\">" + esc(f[3]) + "</a>";
                rows.append("<li>").append(media(p, "mini-media")).append("<div><b>").append(esc(p.name)).append("</b>")
                    .append("<span>Ảnh: <a href=\"").append(esc(f[5])).append("\" rel=\"noopener\">").append(esc(f[1]))
                    .append("</a>, tác giả ").append(esc(f[2])).append(". Giấy phép ").append(license).append(".</span></div></li>");
            }
        } catch (java.io.IOException e) {
            rows.append("<li>Không đọc được danh sách nguồn ảnh.</li>");
        }
        return layout(s, "Nguồn ảnh sản phẩm", null, null, "<div class=\"wrap page narrow-page\">"
                + "<h1 class=\"page-title\">Nguồn ảnh sản phẩm</h1>"
                + "<p class=\"muted\">Ảnh sản phẩm được lấy từ Wikimedia Commons và Openverse, dùng theo giấy phép tự do "
                + "của từng tác giả. Ảnh chỉ mang tính minh họa.</p>"
                + "<ul class=\"credits\">" + rows + "</ul></div>");
    }

    public String notFound(Session s) {
        return layout(s, "Không tìm thấy trang", null, null, "<div class=\"wrap page\"><div class=\"empty big\">"
                + "<span class=\"empty-icon\">" + ICON_COMPASS + "</span><h1>Không tìm thấy trang này</h1>"
                + "<p>Đường dẫn có thể đã sai hoặc sản phẩm không còn bán.</p>"
                + "<a class=\"btn btn-lg\" href=\"/\">Về trang chủ</a></div></div>");
    }
}
