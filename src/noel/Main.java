package noel;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Map;
import java.util.concurrent.Executors;

/** Điểm khởi động web server và định tuyến các đường dẫn. */
public class Main {
    private static final Path STATIC_DIR = Path.of("public").toAbsolutePath().normalize();
    private static final String DEFAULT_PASSWORD = "admin123";
    private static final Path IMG_DIR = STATIC_DIR.resolve("img");
    private static final int MAX_BODY = 6 * 1024 * 1024;   // giới hạn dữ liệu gửi lên
    private static final int MAX_IMAGE = 5 * 1024 * 1024;  // giới hạn một ảnh

    private final Store store;
    private final Pages pages;
    private final AdminPages admin;
    private final byte[] adminPassword;

    Main(Store store, String adminPassword) {
        this.store = store;
        this.pages = new Pages(store);
        this.admin = new AdminPages(store);
        this.adminPassword = adminPassword.getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        String pw = System.getenv("NOEL_ADMIN_PASSWORD");
        if (pw == null || pw.isBlank()) pw = DEFAULT_PASSWORD;

        Main app = new Main(new Store(Path.of("data")), pw);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", app::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Noel Shop dang chay tai http://localhost:" + port);
        System.out.println("Trang quan tri:        http://localhost:" + port + "/admin");
        if (pw.equals(DEFAULT_PASSWORD)) {
            System.out.println("Mat khau quan tri mac dinh la \"" + DEFAULT_PASSWORD
                    + "\". Hay dat bien moi truong NOEL_ADMIN_PASSWORD de doi.");
        }
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            if (path.startsWith("/static/")) {
                serveStatic(ex, path.substring("/static/".length()));
                return;
            }
            ex.getResponseHeaders().set("Cache-Control", "no-store");
            Session s = Session.of(ex);
            Map<String, String> q = Http.parseForm(ex.getRequestURI().getRawQuery());
            Map<String, String> f = Map.of();
            Map<String, Http.Part> files = Map.of();
            if ("POST".equals(method)) {
                byte[] body = ex.getRequestBody().readNBytes(MAX_BODY + 1);
                if (body.length > MAX_BODY) {
                    s.flash("Dữ liệu gửi lên quá lớn (tối đa 5 MB cho ảnh). Hãy chọn ảnh nhỏ hơn.", true);
                    String ref = ex.getRequestHeaders().getFirst("Referer");
                    Http.redirect(ex, ref != null && ref.contains("/admin/") ? ref.substring(ref.indexOf("/admin/")) : "/");
                    return;
                }
                String boundary = Http.boundary(ex.getRequestHeaders().getFirst("Content-Type"));
                if (boundary != null) {
                    Map<String, String> fields = new java.util.HashMap<>();
                    Map<String, Http.Part> uploads = new java.util.HashMap<>();
                    for (Http.Part part : Http.parseMultipart(body, boundary).values()) {
                        if (part.filename() == null) fields.put(part.name(), part.text());
                        else if (part.data().length > 0) uploads.put(part.name(), part);
                    }
                    f = fields;
                    files = uploads;
                } else {
                    f = Http.parseForm(new String(body, StandardCharsets.UTF_8));
                }
            }

            synchronized (s) {
                if (path.startsWith("/admin")) {
                    handleAdmin(ex, s, method, path, q, f, files);
                } else {
                    handleShop(ex, s, method, path, q, f);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Http.html(ex, 500, "<h1>Lỗi máy chủ</h1>");
        } finally {
            ex.close();
        }
    }

    // ---------- Phía khách hàng ----------

    private void handleShop(HttpExchange ex, Session s, String method, String path,
                            Map<String, String> q, Map<String, String> f) throws IOException {
        switch (method + " " + path) {
            case "GET /" -> Http.html(ex, 200, pages.home(s, q.get("q"), q.get("cat"), q.get("sort")));
            case "GET /product" -> {
                Product p = store.visibleProduct(Http.toInt(q.get("id"), -1));
                if (p == null) Http.html(ex, 404, pages.notFound(s));
                else Http.html(ex, 200, pages.product(s, p));
            }
            case "GET /cart" -> Http.html(ex, 200, pages.cart(s));
            case "GET /credits" -> Http.html(ex, 200, pages.credits(s));
            case "POST /cart/add" -> addToCart(ex, s, f);
            case "POST /cart/update" -> updateCart(ex, s, f);
            case "POST /cart/coupon" -> applyCoupon(ex, s, f);
            case "GET /checkout" -> {
                if (s.cart.isEmpty()) Http.redirect(ex, "/cart");
                else Http.html(ex, 200, pages.checkout(s));
            }
            case "POST /checkout" -> checkout(ex, s, f);
            case "GET /order" -> {
                // Chỉ người vừa đặt (cùng phiên) mới xem được trang này; người khác dùng trang tra cứu.
                Order o = store.order(Http.toInt(q.get("id"), -1));
                if (o == null || !s.myOrders.contains(o.id())) Http.html(ex, 404, pages.notFound(s));
                else Http.html(ex, 200, pages.order(s, o));
            }
            case "GET /tracking" -> {
                String id = q.get("id");
                String phone = q.getOrDefault("phone", "");
                Order o = id == null ? null : store.orderFor(Http.toInt(id.replace("#", ""), -1), phone);
                Http.html(ex, 200, pages.tracking(s, id, phone, o));
            }
            case "POST /tracking/cancel" -> {
                Order o = store.orderFor(Http.toInt(f.get("id"), -1), f.get("phone"));
                if (o != null && o.status() == OrderStatus.PENDING && store.cancel(o)) {
                    s.flash("Đã hủy đơn hàng #" + o.id() + ".", false);
                } else if (o != null) {
                    s.flash("Đơn hàng đã được xác nhận nên không thể tự hủy. Hãy liên hệ cửa hàng.", true);
                }
                Http.redirect(ex, o == null ? "/tracking"
                        : "/tracking?id=" + o.id() + "&phone=" + Http.url(o.phone()));
            }
            default -> Http.html(ex, 404, pages.notFound(s));
        }
    }

    private void addToCart(HttpExchange ex, Session s, Map<String, String> f) throws IOException {
        Product p = store.visibleProduct(Http.toInt(f.get("id"), -1));
        if (p == null) {
            Http.redirect(ex, "/");
            return;
        }
        int qty = Math.max(1, Http.toInt(f.get("qty"), 1));
        int inCart = s.cart.getOrDefault(p.id, 0);
        int newQty = Math.min(inCart + qty, p.getStock());
        if (newQty <= inCart) {
            s.flash("Không thêm được: \"" + p.name + "\" chỉ còn " + p.getStock() + " sản phẩm và bạn đã có "
                    + inCart + " trong giỏ.", true);
        } else {
            s.cart.put(p.id, newQty);
            s.flash("Đã thêm " + (newQty - inCart) + " \"" + p.name + "\" vào giỏ hàng.", false);
        }
        String back = ex.getRequestHeaders().getFirst("Referer");
        Http.redirect(ex, back != null && !back.contains("/cart") ? back : "/cart");
    }

    private void updateCart(HttpExchange ex, Session s, Map<String, String> f) throws IOException {
        Product p = store.product(Http.toInt(f.get("id"), -1));
        if (p != null) {
            int qty = Http.toInt(f.get("qty"), 0);
            if (qty <= 0) {
                s.cart.remove(p.id);
                s.flash("Đã xóa \"" + p.name + "\" khỏi giỏ hàng.", false);
            } else {
                if (qty > p.getStock()) s.flash("\"" + p.name + "\" chỉ còn " + p.getStock() + " sản phẩm.", true);
                s.cart.put(p.id, Math.min(qty, p.getStock()));
            }
        }
        Http.redirect(ex, "/cart");
    }

    private void applyCoupon(HttpExchange ex, Session s, Map<String, String> f) throws IOException {
        String code = f.getOrDefault("code", "").trim().toUpperCase();
        if (code.isEmpty()) {
            s.coupon = null;
            s.flash("Đã bỏ mã giảm giá.", false);
        } else if (Store.COUPONS.containsKey(code)) {
            s.coupon = code;
            s.flash("Đã áp dụng mã " + code + ": giảm " + Store.COUPONS.get(code) + "%.", false);
        } else {
            s.flash("Mã \"" + code + "\" không tồn tại hoặc đã hết hạn.", true);
        }
        Http.redirect(ex, "/cart");
    }

    private void checkout(HttpExchange ex, Session s, Map<String, String> f) throws IOException {
        String name = f.getOrDefault("name", "").trim();
        String phone = Store.normalizePhone(f.getOrDefault("phone", ""));
        String address = f.getOrDefault("address", "").trim();
        String note = f.getOrDefault("note", "").trim();
        s.lastForm = Map.of("name", name, "phone", phone, "address", address, "note", note);

        String error = name.isEmpty() ? "Nhập họ tên người nhận."
                : !phone.matches("0\\d{9,10}") ? "Số điện thoại phải có 10 hoặc 11 chữ số và bắt đầu bằng 0."
                : address.length() < 10 ? "Nhập địa chỉ đầy đủ: số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố."
                : null;
        if (error != null) {
            s.flash(error, true);
            Http.redirect(ex, "/checkout");
            return;
        }
        try {
            Order o = store.placeOrder(store.quote(s.cart, s.coupon), name, phone, address, note);
            s.cart.clear();
            s.coupon = null;
            s.lastForm = Map.of();
            s.myOrders.add(o.id());
            Http.redirect(ex, "/order?id=" + o.id());
        } catch (IllegalStateException e) {
            s.flash(e.getMessage(), true);
            Http.redirect(ex, "/cart");
        }
    }

    // ---------- Quản trị ----------

    private void handleAdmin(HttpExchange ex, Session s, String method, String path,
                             Map<String, String> q, Map<String, String> f,
                             Map<String, Http.Part> files) throws IOException {
        String route = method + " " + path;
        if (route.equals("GET /admin/login")) {
            if (s.admin) Http.redirect(ex, "/admin/orders");
            else Http.html(ex, 200, admin.login(s));
            return;
        }
        if (route.equals("POST /admin/login")) {
            byte[] given = f.getOrDefault("password", "").getBytes(StandardCharsets.UTF_8);
            if (MessageDigest.isEqual(given, adminPassword)) {
                s.admin = true;
                Http.redirect(ex, "/admin/orders");
            } else {
                s.flash("Mật khẩu không đúng.", true);
                Http.redirect(ex, "/admin/login");
            }
            return;
        }
        if (!s.admin) {
            if (path.startsWith("/admin/api/")) Http.send(ex, 401, "text/plain", new byte[0]);
            else Http.redirect(ex, "/admin/login");
            return;
        }

        switch (route) {
            case "GET /admin", "GET /admin/" -> Http.redirect(ex, "/admin/orders");
            case "POST /admin/logout" -> {
                s.admin = false;
                Http.redirect(ex, "/admin/login");
            }
            case "GET /admin/orders" ->
                    Http.html(ex, 200, admin.orders(s, OrderStatus.parse(q.get("status")), q.get("q")));
            case "GET /admin/order" -> {
                Order o = store.order(Http.toInt(q.get("id"), -1));
                if (o == null) {
                    s.flash("Không tìm thấy đơn hàng.", true);
                    Http.redirect(ex, "/admin/orders");
                } else {
                    Http.html(ex, 200, admin.order(s, o));
                }
            }
            case "POST /admin/order/advance" -> {
                Order o = store.order(Http.toInt(f.get("id"), -1));
                if (o != null && store.advance(o)) {
                    s.flash("Đơn #" + o.id() + " chuyển sang \"" + o.status().label + "\".", false);
                }
                Http.redirect(ex, o == null || "list".equals(f.get("back"))
                        ? backTo(ex, "/admin/orders") : "/admin/order?id=" + o.id());
            }
            case "POST /admin/order/cancel" -> {
                Order o = store.order(Http.toInt(f.get("id"), -1));
                if (o != null && store.cancel(o)) {
                    s.flash("Đã hủy đơn #" + o.id() + " và trả hàng về kho.", false);
                }
                Http.redirect(ex, o == null ? "/admin/orders" : "/admin/order?id=" + o.id());
            }
            case "GET /admin/products" -> {
                String show = q.get("show");
                Http.html(ex, 200, admin.products(s, "hidden".equals(show) || "visible".equals(show) ? show : null));
            }
            case "GET /admin/product/new" -> Http.html(ex, 200, admin.productForm(s, null, takeAdminForm(s)));
            case "GET /admin/product/edit" -> {
                Product p = store.product(Http.toInt(q.get("id"), -1));
                if (p == null) {
                    s.flash("Không tìm thấy sản phẩm.", true);
                    Http.redirect(ex, "/admin/products");
                } else {
                    Http.html(ex, 200, admin.productForm(s, p, takeAdminForm(s)));
                }
            }
            case "POST /admin/product/save" -> saveProduct(ex, s, f, files);
            case "POST /admin/product/toggle" -> {
                Product p = store.product(Http.toInt(f.get("id"), -1));
                if (p != null) {
                    store.setVisible(p, !p.visible);
                    s.flash(p.visible ? "Đã hiện \"" + p.name + "\" trên cửa hàng."
                                      : "Đã ẩn \"" + p.name + "\". Khách không còn thấy sản phẩm này.", false);
                }
                String ref = ex.getRequestHeaders().getFirst("Referer");
                Http.redirect(ex, ref != null && ref.contains("/admin/products") ? ref.substring(ref.indexOf("/admin/products"))
                        : "/admin/products");
            }
            case "POST /admin/products/stock" -> {
                Product p = store.product(Http.toInt(f.get("id"), -1));
                int stock = Http.toInt(f.get("stock"), -1);
                if (p != null && stock >= 0) {
                    store.setStock(p, stock);
                    s.flash("Đã cập nhật tồn kho \"" + p.name + "\": " + stock + ".", false);
                } else {
                    s.flash("Số lượng tồn kho không hợp lệ.", true);
                }
                Http.redirect(ex, "/admin/products");
            }
            case "GET /admin/api/stats" -> Http.json(ex, "{\"pending\":" + store.countByStatus().get(OrderStatus.PENDING)
                    + ",\"latest\":" + store.latestOrderId() + "}");
            default -> Http.redirect(ex, "/admin/orders");
        }
    }

    private static Map<String, String> takeAdminForm(Session s) {
        Map<String, String> form = s.adminForm;
        s.adminForm = Map.of();
        return form;
    }

    /** "250.000", "250,000 đ" hoặc "250000" -> 250000; rỗng -> blankValue; sai -> -1. */
    private static long parseMoney(String s, long blankValue) {
        if (s == null || s.isBlank()) return blankValue;
        String digits = s.replaceAll("[\\s.,₫đĐdD]", "");
        if (!digits.matches("\\d{1,12}")) return -1;
        return Long.parseLong(digits);
    }

    /** Thêm mới (không có id) hoặc cập nhật sản phẩm, kèm ảnh tải lên nếu có. */
    private void saveProduct(HttpExchange ex, Session s, Map<String, String> f,
                             Map<String, Http.Part> files) throws IOException {
        Product existing = null;
        if (f.containsKey("id")) {
            existing = store.product(Http.toInt(f.get("id"), -1));
            if (existing == null) {
                s.flash("Không tìm thấy sản phẩm.", true);
                Http.redirect(ex, "/admin/products");
                return;
            }
        }
        String back = existing == null ? "/admin/product/new" : "/admin/product/edit?id=" + existing.id;
        String name = f.getOrDefault("name", "").trim();
        String category = f.getOrDefault("category", "").trim();
        String description = f.getOrDefault("description", "").trim().replace("\r\n", "\n");
        long price = parseMoney(f.get("price"), -1);
        long oldPrice = parseMoney(f.get("oldPrice"), 0);
        int stock = Http.toInt(f.get("stock"), -1);
        boolean visible = f.containsKey("visible");
        Http.Part image = files.get("image");
        String ext = image == null ? null : Http.imageExtension(image.data());

        String error = name.isEmpty() ? "Nhập tên sản phẩm."
                : name.length() > 120 ? "Tên sản phẩm dài tối đa 120 ký tự."
                : category.isEmpty() ? "Chọn hoặc nhập danh mục."
                : category.length() > 40 ? "Tên danh mục dài tối đa 40 ký tự."
                : price <= 0 ? "Giá bán phải là số lớn hơn 0, ví dụ 250000."
                : oldPrice < 0 ? "Giá gốc phải là số, hoặc để trống nếu không giảm giá."
                : oldPrice > 0 && oldPrice <= price ? "Giá gốc phải cao hơn giá bán. Để trống nếu không giảm giá."
                : stock < 0 ? "Tồn kho phải là số từ 0 trở lên."
                : description.isEmpty() ? "Nhập mô tả sản phẩm."
                : description.length() > 1000 ? "Mô tả dài tối đa 1000 ký tự."
                : image != null && image.data().length > MAX_IMAGE ? "Ảnh lớn hơn 5 MB. Hãy chọn ảnh nhỏ hơn."
                : image != null && ext == null ? "File đã chọn không phải ảnh JPG, PNG hoặc WebP."
                : null;
        if (error != null) {
            s.adminForm = new java.util.HashMap<>(f);
            s.flash(error + (image != null ? " Ảnh đã chọn chưa được lưu, hãy chọn lại." : ""), true);
            Http.redirect(ex, back);
            return;
        }

        Product p = existing;
        if (p == null) {
            p = store.createProduct(name, category, price, oldPrice, description, stock, visible);
        } else {
            store.updateProduct(p, name, category, price, oldPrice, description, stock, visible, null);
        }
        if (image != null) {
            // Tên file kèm thời điểm tải lên, để trình duyệt không hiện nhầm ảnh cũ.
            String file = "u" + p.id + "-" + System.currentTimeMillis() + "." + ext;
            Files.createDirectories(IMG_DIR);
            Files.write(IMG_DIR.resolve(file), image.data());
            String old = p.imageFile;
            store.setImage(p, file);
            if (old != null && old.startsWith("u")) Files.deleteIfExists(IMG_DIR.resolve(old)); // ảnh tải lên trước đó
        }
        s.flash((existing == null ? "Đã thêm \"" : "Đã lưu \"") + p.name + "\""
                + (p.visible ? ". Sản phẩm đang hiện trên cửa hàng." : ". Sản phẩm đang ẩn, khách chưa thấy."), false);
        Http.redirect(ex, "/admin/products");
    }

    /** Quay lại trang danh sách kèm bộ lọc đang dùng, nếu có. */
    private static String backTo(HttpExchange ex, String fallback) {
        String ref = ex.getRequestHeaders().getFirst("Referer");
        if (ref != null) {
            int i = ref.indexOf("/admin/orders");
            if (i >= 0) return ref.substring(i);
        }
        return fallback;
    }

    private void serveStatic(HttpExchange ex, String name) throws IOException {
        Path file = STATIC_DIR.resolve(name).normalize();
        if (!file.startsWith(STATIC_DIR) || !Files.isRegularFile(file)) {
            Http.send(ex, 404, "text/plain", "Not found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = name.endsWith(".css") ? "text/css; charset=utf-8"
                : name.endsWith(".js") ? "text/javascript; charset=utf-8"
                : name.endsWith(".svg") ? "image/svg+xml"
                : name.endsWith(".jpg") || name.endsWith(".jpeg") ? "image/jpeg"
                : name.endsWith(".png") ? "image/png"
                : name.endsWith(".webp") ? "image/webp"
                : "text/plain; charset=utf-8";
        // Luôn kiểm tra bản mới, để khi thay ảnh hoặc CSS thì tải lại trang là thấy ngay.
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        Http.send(ex, 200, type, Files.readAllBytes(file));
    }
}
