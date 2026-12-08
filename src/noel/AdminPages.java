package noel;

import java.util.List;
import java.util.Map;

import static noel.Http.esc;
import static noel.Http.money;
import static noel.Http.url;
import static noel.Pages.TIME;

/** HTML cho khu vực quản trị. */
public class AdminPages {
    private final Store store;

    public AdminPages(Store store) { this.store = store; }

    private String layout(Session s, String title, String active, String body) {
        long pending = store.countByStatus().get(OrderStatus.PENDING);
        return Pages.head(title + " | Quản trị Noel Shop")
                + "<body class=\"admin\" data-latest=\"" + store.latestOrderId() + "\">"
                + "<header class=\"admin-bar\"><div class=\"wrap-wide admin-bar-inner\">"
                + "<a class=\"brand\" href=\"/admin/orders\">" + Pages.BRAND_MARK + "Noel Shop"
                + "<span class=\"brand-sub\">Quản trị</span></a>"
                + "<nav class=\"admin-nav\">"
                + "<a href=\"/admin/orders\"" + ("orders".equals(active) ? " aria-current=\"page\"" : "") + ">Đơn hàng"
                + "<span class=\"count\" id=\"pending-badge\" title=\"Đơn chờ xác nhận\"" + (pending == 0 ? " hidden" : "") + ">"
                + pending + "</span></a>"
                + "<a href=\"/admin/products\"" + ("products".equals(active) ? " aria-current=\"page\"" : "") + ">Sản phẩm và tồn kho</a>"
                + "<a href=\"/\" target=\"_blank\" rel=\"noopener\">Xem cửa hàng</a></nav>"
                + "<form method=\"post\" action=\"/admin/logout\"><button class=\"text-btn\">Đăng xuất</button></form>"
                + "</div></header>"
                + "<div class=\"new-orders\" id=\"new-orders\" role=\"status\" hidden><div class=\"wrap-wide\">"
                + "<span></span><a class=\"btn btn-sm btn-gold\" href=\"/admin/orders?status=PENDING\">Xem đơn mới</a></div></div>"
                + "<main class=\"wrap-wide admin-main\" id=\"main\">" + s.takeFlashHtml() + body + "</main>"
                + "<script src=\"/static/admin.js\" defer></script></body></html>";
    }

    public String login(Session s) {
        return Pages.head("Đăng nhập quản trị | Noel Shop") + "<body class=\"admin login-page\"><main class=\"login-box\">"
                + "<p class=\"brand\">" + Pages.BRAND_MARK + "Noel Shop</p>"
                + "<h1>Đăng nhập quản trị</h1>" + s.takeFlashHtml()
                + "<form class=\"form\" method=\"post\" action=\"/admin/login\">"
                + "<div class=\"field\"><label for=\"pw\">Mật khẩu</label>"
                + "<input id=\"pw\" type=\"password\" name=\"password\" required autofocus autocomplete=\"current-password\"></div>"
                + "<button class=\"btn btn-lg btn-block\">Đăng nhập</button></form>"
                + "<a class=\"back-link\" href=\"/\">Về cửa hàng</a></main></body></html>";
    }

    static String pill(OrderStatus st) {
        return "<span class=\"pill st-" + st.name().toLowerCase() + "\">" + st.label + "</span>";
    }

    // ---------- Danh sách đơn ----------

    public String orders(Session s, OrderStatus filter, String q) {
        Map<OrderStatus, Long> counts = store.countByStatus();
        long all = counts.values().stream().mapToLong(Long::longValue).sum();

        StringBuilder tabs = new StringBuilder("<nav class=\"tabs\" aria-label=\"Lọc theo trạng thái\">");
        tabs.append(tab(null, "Tất cả", all, filter, q));
        for (OrderStatus st : OrderStatus.values()) tabs.append(tab(st, st.label, counts.get(st), filter, q));
        tabs.append("</nav>");

        List<Order> list = store.findOrders(filter, q);
        StringBuilder rows = new StringBuilder();
        for (Order o : list) {
            List<Order.Line> lines = o.quote().lines();
            String items = lines.isEmpty() ? "" : esc(lines.get(0).name()) + " × " + lines.get(0).qty()
                    + (lines.size() > 1 ? "<small>và " + (lines.size() - 1) + " sản phẩm khác</small>" : "");
            rows.append("<tr class=\"").append(o.status() == OrderStatus.PENDING ? "is-new" : "").append("\">")
                .append("<td><a class=\"order-link\" href=\"/admin/order?id=").append(o.id()).append("\">#").append(o.id()).append("</a></td>")
                .append("<td>").append(o.createdAt().format(TIME)).append("</td>")
                .append("<td><b>").append(esc(o.name())).append("</b><small>").append(esc(o.phone())).append("</small></td>")
                .append("<td class=\"items-cell\">").append(items).append("</td>")
                .append("<td class=\"num\">").append(money(o.quote().total())).append("</td>")
                .append("<td>").append(pill(o.status())).append("</td>")
                .append("<td class=\"num\">").append(o.status().nextAction() == null
                        ? "<a class=\"text-btn\" href=\"/admin/order?id=" + o.id() + "\">Xem</a>"
                        : "<form method=\"post\" action=\"/admin/order/advance\"><input type=\"hidden\" name=\"id\" value=\"" + o.id()
                          + "\"><input type=\"hidden\" name=\"back\" value=\"list\"><button class=\"btn btn-sm\">"
                          + o.status().nextAction() + "</button></form>")
                .append("</td></tr>");
        }

        String table = list.isEmpty()
                ? "<div class=\"empty\"><p>" + (all == 0 ? "Chưa có đơn hàng nào. Đơn mới sẽ hiện ở đây ngay khi khách đặt."
                                                      : "Không có đơn nào khớp với bộ lọc.") + "</p></div>"
                : "<div class=\"table-wrap\"><table class=\"data\"><thead><tr><th>Mã đơn</th><th>Thời gian đặt</th>"
                  + "<th>Khách hàng</th><th>Sản phẩm</th><th class=\"num\">Tổng tiền</th><th>Trạng thái</th>"
                  + "<th class=\"num\"><span class=\"sr-only\">Thao tác</span></th></tr></thead><tbody>" + rows + "</tbody></table></div>";

        return layout(s, "Đơn hàng", "orders", "<div class=\"admin-head\"><h1>Đơn hàng</h1>"
                + "<form class=\"admin-search\" action=\"/admin/orders\" method=\"get\">"
                + (filter != null ? "<input type=\"hidden\" name=\"status\" value=\"" + filter.name() + "\">" : "")
                + "<input type=\"search\" name=\"q\" value=\"" + esc(q) + "\" placeholder=\"Tìm mã đơn, tên hoặc số điện thoại\" aria-label=\"Tìm đơn hàng\">"
                + "<button class=\"btn btn-outline btn-sm\">Tìm</button></form></div>"
                + "<dl class=\"kpis\">"
                + "<div class=\"kpi-alert\"><dt>Chờ xác nhận</dt><dd>" + counts.get(OrderStatus.PENDING) + "</dd></div>"
                + "<div><dt>Đơn đặt hôm nay</dt><dd>" + store.ordersToday() + "</dd></div>"
                + "<div><dt>Đang giao</dt><dd>" + counts.get(OrderStatus.SHIPPING) + "</dd></div>"
                + "<div><dt>Doanh thu (không tính đơn hủy)</dt><dd>" + money(store.revenue()) + "</dd></div></dl>"
                + tabs + table);
    }

    private static String tab(OrderStatus st, String label, long n, OrderStatus current, String q) {
        String href = "/admin/orders" + (st == null ? "" : "?status=" + st.name())
                + (q == null || q.isBlank() ? "" : (st == null ? "?" : "&") + "q=" + url(q));
        return "<a href=\"" + href + "\"" + (st == current ? " aria-current=\"page\"" : "") + ">" + label
                + "<span>" + n + "</span></a>";
    }

    // ---------- Chi tiết đơn ----------

    public String order(Session s, Order o) {
        OrderStatus st = o.status();
        StringBuilder items = new StringBuilder();
        for (Order.Line l : o.quote().lines()) {
            Product p = l.product();
            items.append("<tr><td><span class=\"cell-product\">").append(Pages.media(p, "mini-media"))
                 .append(esc(l.name())).append("</span></td>")
                 .append("<td class=\"num\">").append(money(l.price())).append("</td><td class=\"num\">").append(l.qty())
                 .append("</td><td class=\"num\">").append(money(l.total())).append("</td></tr>");
        }
        Order.Quote q = o.quote();
        StringBuilder history = new StringBuilder("<ol class=\"timeline\">");
        for (Order.Event e : o.history()) {
            history.append("<li><b>").append(e.status().label).append("</b><small>").append(e.at().format(TIME)).append("</small></li>");
        }
        history.append("</ol>");

        String actions = st.isOpen()
                ? "<div class=\"actions\"><form method=\"post\" action=\"/admin/order/advance\"><input type=\"hidden\" name=\"id\" value=\""
                  + o.id() + "\"><button class=\"btn btn-lg btn-block\">" + st.nextAction() + "</button></form>"
                  + "<form method=\"post\" action=\"/admin/order/cancel\" data-confirm=\"Hủy đơn #" + o.id()
                  + "? Hàng trong đơn sẽ được trả về kho.\"><input type=\"hidden\" name=\"id\" value=\"" + o.id()
                  + "\"><button class=\"btn btn-outline-danger btn-block\">Hủy đơn</button></form></div>"
                : "<p class=\"muted\">" + (st == OrderStatus.DONE ? "Đơn đã giao xong." : "Đơn đã bị hủy, hàng đã trả về kho.") + "</p>";

        return layout(s, "Đơn #" + o.id(), "orders", "<nav class=\"crumbs no-print\"><a href=\"/admin/orders\">Đơn hàng</a><span>/</span>#" + o.id() + "</nav>"
                + "<div class=\"admin-head\"><div><h1>Đơn hàng #" + o.id() + " " + pill(st) + "</h1>"
                + "<p class=\"muted\">Đặt lúc " + o.createdAt().format(TIME) + "</p></div>"
                + "<button class=\"btn btn-outline btn-sm no-print\" type=\"button\" onclick=\"window.print()\">In phiếu giao hàng</button></div>"
                + "<div class=\"admin-detail\"><div>"
                + "<section class=\"panel\"><h2>Khách hàng</h2><dl class=\"info\">"
                + "<div><dt>Người nhận</dt><dd>" + esc(o.name()) + "</dd></div>"
                + "<div><dt>Điện thoại</dt><dd><a href=\"tel:" + esc(o.phone()) + "\">" + esc(o.phone()) + "</a></dd></div>"
                + "<div><dt>Địa chỉ</dt><dd>" + esc(o.address()) + "</dd></div>"
                + "<div><dt>Ghi chú</dt><dd>" + (o.note().isBlank() ? "<span class=\"muted\">Không có</span>" : esc(o.note())) + "</dd></div>"
                + "<div><dt>Thanh toán</dt><dd>Thu tiền khi giao hàng: <b>" + money(q.total()) + "</b></dd></div></dl></section>"
                + "<section class=\"panel\"><h2>Sản phẩm</h2><div class=\"table-wrap\"><table class=\"data\"><thead><tr><th>Sản phẩm</th>"
                + "<th class=\"num\">Đơn giá</th><th class=\"num\">Số lượng</th><th class=\"num\">Thành tiền</th></tr></thead><tbody>"
                + items + "</tbody></table></div>"
                + "<dl class=\"summary\"><div><dt>Tạm tính</dt><dd>" + money(q.subtotal()) + "</dd></div>"
                + (q.discount() > 0 ? "<div class=\"discount\"><dt>Mã " + esc(q.coupon()) + "</dt><dd>−" + money(q.discount()) + "</dd></div>" : "")
                + "<div><dt>Phí giao hàng</dt><dd>" + (q.shipping() == 0 ? "Miễn phí" : money(q.shipping())) + "</dd></div>"
                + "<div class=\"total\"><dt>Tổng cộng</dt><dd>" + money(q.total()) + "</dd></div></dl></section></div>"
                + "<aside class=\"no-print\"><section class=\"panel\"><h2>Xử lý đơn</h2>" + actions + "</section>"
                + "<section class=\"panel\"><h2>Lịch sử</h2>" + history + "</section></aside></div>");
    }

    // ---------- Sản phẩm & tồn kho ----------

    public String products(Session s, String filter) {
        Map<Integer, Integer> sold = store.soldCounts();
        List<Product> all = new java.util.ArrayList<>(store.products());
        java.util.Collections.reverse(all); // sản phẩm mới thêm lên đầu
        long hidden = all.stream().filter(p -> !p.visible).count();
        List<Product> list = "hidden".equals(filter) ? all.stream().filter(p -> !p.visible).toList()
                : "visible".equals(filter) ? all.stream().filter(p -> p.visible).toList() : all;

        StringBuilder rows = new StringBuilder();
        for (Product p : list) {
            int stock = p.getStock();
            String status = !p.visible ? "<span class=\"pill st-cancelled\">Đã ẩn</span>"
                    : stock == 0 ? "<span class=\"pill st-cancelled\">Hết hàng</span>"
                    : stock <= 10 ? "<span class=\"pill st-pending\">Sắp hết</span>"
                    : "<span class=\"pill st-done\">Đang bán</span>";
            rows.append("<tr class=\"").append(p.visible ? "" : "is-hidden").append("\">")
                .append("<td><span class=\"cell-product\">").append(Pages.media(p, "mini-media"))
                .append("<span><a href=\"/admin/product/edit?id=").append(p.id).append("\">").append(esc(p.name)).append("</a>")
                .append(p.isNew() ? "<small>Thêm ngày " + p.addedOn.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "</small>" : "")
                .append("</span></span></td>")
                .append("<td>").append(esc(p.category)).append("</td>")
                .append("<td class=\"num\">").append(money(p.price))
                .append(p.oldPrice > 0 ? "<small><s>" + money(p.oldPrice) + "</s></small>" : "").append("</td>")
                .append("<td class=\"num\">").append(sold.getOrDefault(p.id, 0)).append("</td>")
                .append("<td>").append(status).append("</td>")
                .append("<td class=\"num\"><form class=\"stock-form\" method=\"post\" action=\"/admin/products/stock\">")
                .append("<input type=\"hidden\" name=\"id\" value=\"").append(p.id).append("\">")
                .append("<input type=\"number\" name=\"stock\" min=\"0\" value=\"").append(stock)
                .append("\" aria-label=\"Tồn kho ").append(esc(p.name)).append("\">")
                .append("<button class=\"btn btn-outline btn-sm\">Lưu</button></form></td>")
                .append("<td class=\"num\"><div class=\"row-actions\"><a class=\"btn btn-outline btn-sm\" href=\"/admin/product/edit?id=")
                .append(p.id).append("\">Sửa</a>")
                .append("<form method=\"post\" action=\"/admin/product/toggle\"><input type=\"hidden\" name=\"id\" value=\"").append(p.id)
                .append("\"><button class=\"text-btn\">").append(p.visible ? "Ẩn" : "Hiện lại").append("</button></form></div></td></tr>");
        }

        String tabs = "<nav class=\"tabs\" aria-label=\"Lọc sản phẩm\">"
                + "<a href=\"/admin/products\"" + (filter == null ? " aria-current=\"page\"" : "") + ">Tất cả<span>" + all.size() + "</span></a>"
                + "<a href=\"/admin/products?show=visible\"" + ("visible".equals(filter) ? " aria-current=\"page\"" : "") + ">Đang bán<span>" + (all.size() - hidden) + "</span></a>"
                + "<a href=\"/admin/products?show=hidden\"" + ("hidden".equals(filter) ? " aria-current=\"page\"" : "") + ">Đã ẩn<span>" + hidden + "</span></a></nav>";

        return layout(s, "Sản phẩm và tồn kho", "products", "<div class=\"admin-head\"><div><h1>Sản phẩm và tồn kho</h1>"
                + "<p class=\"muted\">Khi khách đặt hàng, tồn kho tự trừ; khi hủy đơn, hàng được cộng lại. "
                + "Sản phẩm bị ẩn không hiện với khách nhưng vẫn giữ trong các đơn cũ.</p></div>"
                + "<a class=\"btn\" href=\"/admin/product/new\">Thêm sản phẩm</a></div>"
                + tabs
                + (list.isEmpty() ? "<div class=\"empty\"><p>Không có sản phẩm nào.</p></div>"
                   : "<div class=\"table-wrap\"><table class=\"data\"><thead><tr><th>Sản phẩm</th><th>Danh mục</th>"
                     + "<th class=\"num\">Giá bán</th><th class=\"num\">Đã bán</th><th>Trạng thái</th>"
                     + "<th class=\"num\">Tồn kho</th><th class=\"num\"><span class=\"sr-only\">Thao tác</span></th></tr></thead><tbody>"
                     + rows + "</tbody></table></div>"));
    }

    // ---------- Thêm / sửa sản phẩm ----------

    /**
     * Biểu mẫu thêm (p == null) hoặc sửa sản phẩm. form chứa giá trị người dùng vừa nhập
     * khi lần lưu trước bị lỗi, để không phải gõ lại.
     */
    public String productForm(Session s, Product p, Map<String, String> form) {
        boolean isNew = p == null;
        java.util.function.BiFunction<String, String, String> v = (key, current) ->
                esc(form.containsKey(key) ? form.get(key) : current);
        String name = v.apply("name", isNew ? "" : p.name);
        String category = v.apply("category", isNew ? "" : p.category);
        String price = v.apply("price", isNew ? "" : String.valueOf(p.price));
        String oldPrice = v.apply("oldPrice", isNew || p.oldPrice == 0 ? "" : String.valueOf(p.oldPrice));
        String stock = v.apply("stock", isNew ? "" : String.valueOf(p.getStock()));
        String desc = v.apply("description", isNew ? "" : p.description);
        boolean visible = form.containsKey("name") ? form.containsKey("visible") : isNew || p.visible;

        StringBuilder cats = new StringBuilder("<datalist id=\"cats\">");
        for (String c : store.allCategories()) cats.append("<option value=\"").append(esc(c)).append("\">");
        cats.append("</datalist>");

        String preview = isNew || p.imageFile == null || p.imageFile.isBlank()
                ? "<img id=\"img-preview\" src=\"/static/no-image.svg\" alt=\"\">"
                : "<img id=\"img-preview\" src=\"" + p.image() + "\" alt=\"\">";

        String title = isNew ? "Thêm sản phẩm" : "Sửa sản phẩm";
        return layout(s, title, "products", "<nav class=\"crumbs\"><a href=\"/admin/products\">Sản phẩm</a><span>/</span>"
                + (isNew ? "Thêm mới" : esc(p.name)) + "</nav>"
                + "<div class=\"admin-head\"><h1>" + title + "</h1>"
                + (isNew || !p.visible ? "" : "<a class=\"btn btn-outline btn-sm\" href=\"/product?id=" + p.id
                   + "\" target=\"_blank\" rel=\"noopener\">Xem trên cửa hàng</a>") + "</div>"
                + "<form class=\"product-form\" method=\"post\" action=\"/admin/product/save\" enctype=\"multipart/form-data\">"
                + (isNew ? "" : "<input type=\"hidden\" name=\"id\" value=\"" + p.id + "\">")
                + "<div class=\"panel form\">"
                + field("name", "Tên sản phẩm", "<input id=\"name\" name=\"name\" required maxlength=\"120\" value=\"" + name
                        + "\" placeholder=\"Ví dụ: Cây thông Noel 1m5 kèm đèn\">", null)
                + field("category", "Danh mục", "<input id=\"category\" name=\"category\" required maxlength=\"40\" list=\"cats\" value=\""
                        + category + "\" placeholder=\"Chọn hoặc gõ danh mục mới\">" + cats,
                        "Gõ tên mới để tạo danh mục mới; danh mục sẽ hiện trên menu cửa hàng.")
                + "<div class=\"field-row\">"
                + field("price", "Giá bán (₫)", "<input id=\"price\" name=\"price\" required inputmode=\"numeric\" value=\"" + price
                        + "\" placeholder=\"Ví dụ: 250000\">", null)
                + field("oldPrice", "Giá gốc (₫) <span class=\"muted\">(không bắt buộc)</span>", "<input id=\"oldPrice\" name=\"oldPrice\" "
                        + "inputmode=\"numeric\" value=\"" + oldPrice + "\">", "Nhập nếu đang giảm giá: giá gốc phải cao hơn giá bán.")
                + field("stock", "Tồn kho", "<input id=\"stock\" name=\"stock\" required type=\"number\" min=\"0\" value=\"" + stock + "\">", null)
                + "</div>"
                + field("description", "Mô tả", "<textarea id=\"description\" name=\"description\" rows=\"5\" maxlength=\"1000\" required>"
                        + desc + "</textarea>", "Chất liệu, kích thước, cách dùng: khách sẽ đọc phần này trước khi mua.")
                + "<label class=\"check\"><input type=\"checkbox\" name=\"visible\" value=\"1\"" + (visible ? " checked" : "")
                + "><span>Hiển thị trên cửa hàng<small>Bỏ chọn để lưu nháp hoặc tạm ngừng bán.</small></span></label>"
                + "</div>"
                + "<aside class=\"panel image-panel\"><h2>Ảnh sản phẩm</h2><div class=\"img-frame\">" + preview + "</div>"
                + "<label class=\"btn btn-outline btn-block file-btn\">" + (isNew ? "Chọn ảnh" : "Đổi ảnh")
                + "<input type=\"file\" name=\"image\" accept=\"image/jpeg,image/png,image/webp\" data-preview=\"img-preview\"></label>"
                + "<p class=\"hint\">Ảnh JPG, PNG hoặc WebP, tối đa 5 MB. Nên dùng ảnh dọc tỉ lệ 4:5.</p></aside>"
                + "<div class=\"form-actions\"><a class=\"btn btn-outline\" href=\"/admin/products\">Hủy</a>"
                + "<button class=\"btn\">" + (isNew ? "Thêm sản phẩm" : "Lưu thay đổi") + "</button></div>"
                + "</form>");
    }

    private static String field(String id, String label, String control, String hint) {
        return "<div class=\"field\"><label for=\"" + id + "\">" + label + "</label>" + control
                + (hint == null ? "" : "<p class=\"hint\">" + hint + "</p>") + "</div>";
    }
}
