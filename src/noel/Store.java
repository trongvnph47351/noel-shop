package noel;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

/**
 * Dữ liệu cửa hàng: sản phẩm, mã giảm giá, đơn hàng.
 * Sản phẩm, tồn kho và đơn hàng được lưu vào thư mục data/ nên không mất khi khởi động lại.
 */
public class Store {
    public static final long FREE_SHIP_FROM = 500_000;
    public static final long SHIPPING_FEE = 30_000;
    public static final Map<String, Integer> COUPONS = Map.of(
            "NOEL2026", 10,
            "GIANGSINH", 15);

    private final Map<Integer, Product> products = new ConcurrentSkipListMap<>();
    private final Map<Integer, Order> orders = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
    private int orderSeq = 1000;
    private final Path ordersFile;
    private final Path stockFile;
    private final Path productsFile;

    public Store(Path dataDir) throws IOException {
        Files.createDirectories(dataDir);
        ordersFile = dataDir.resolve("orders.txt");
        stockFile = dataDir.resolve("stock.txt");
        productsFile = dataDir.resolve("products.txt");
        load();
        if (!Files.exists(productsFile)) save(); // lần chạy đầu: ghi danh sách sản phẩm mẫu ra file
    }

    private void seedProducts() {
        add("Cây thông Noel 1m8 phủ tuyết", "Cây thông", 890_000, 1_190_000, "#2f7d55",
                "Cây thông nhựa cao cấp, lá dày, phủ tuyết nhân tạo. Chân sắt chắc chắn, lắp ráp trong 10 phút.", 15);
        add("Cây thông mini để bàn 45cm", "Cây thông", 159_000, 0, "#3c8a5f",
                "Nhỏ gọn cho bàn làm việc, quầy lễ tân hoặc phòng ký túc xá. Kèm sẵn dây đèn mini.", 40);
        add("Cây thông 2m4 kèm đèn LED", "Cây thông", 2_450_000, 2_900_000, "#25694a",
                "Cây thông cỡ lớn, tích hợp 500 bóng LED ánh vàng ấm, 8 chế độ nháy.", 6);
        add("Bộ 24 quả châu đỏ và vàng", "Trang trí", 129_000, 169_000, "#c1121f",
                "Quả châu nhựa không vỡ, đường kính 6cm, tông đỏ và vàng kim cổ điển.", 60);
        add("Ngôi sao đỉnh cây ánh kim", "Trang trí", 89_000, 0, "#d4a72c",
                "Ngôi sao 5 cánh phủ kim tuyến, gắn vừa mọi ngọn cây thông.", 50);
        add("Vòng nguyệt quế treo cửa", "Trang trí", 249_000, 0, "#4f8a5b",
                "Vòng lá thông kết nơ đỏ và quả thông tự nhiên, đường kính 40cm.", 25);
        add("Chuông vàng kèm nơ (bộ 6)", "Trang trí", 79_000, 99_000, "#c99a1e",
                "Chuông kim loại kêu leng keng, kèm nơ nhung đỏ để treo cây hoặc cửa.", 80);
        add("Dây đèn LED 10m nháy 8 chế độ", "Đèn LED", 119_000, 0, "#e0a526",
                "100 bóng LED ánh vàng ấm, cắm điện trực tiếp, có điều khiển chế độ nháy.", 100);
        add("Rèm đèn LED thác nước 3x3m", "Đèn LED", 329_000, 399_000, "#6a5acd",
                "Trang trí cửa sổ, ban công, phông nền chụp ảnh. Chống nước IP44.", 30);
        add("Đèn ông già Noel phát sáng", "Đèn LED", 189_000, 0, "#c1121f",
                "Tượng ông già Noel cao 30cm có đèn bên trong, chạy bằng pin AA.", 20);
        add("Hộp quà Giáng sinh (bộ 3 cỡ)", "Quà tặng", 99_000, 0, "#b3202a",
                "Hộp giấy cứng in họa tiết Noel, kèm ruy băng. Ba kích cỡ lồng nhau.", 70);
        add("Gấu bông tuần lộc 35cm", "Quà tặng", 219_000, 269_000, "#9a6338",
                "Tuần lộc mũi đỏ lông mềm mịn, an toàn cho trẻ nhỏ.", 35);
        add("Quả cầu tuyết pha lê", "Quà tặng", 279_000, 0, "#3f7cb5",
                "Quả cầu thủy tinh có cảnh làng tuyết, phát nhạc Jingle Bells khi lên dây cót.", 18);
        add("Mũ Noel nhung đỏ", "Trang phục", 35_000, 0, "#d62839",
                "Mũ ông già Noel viền lông trắng, vừa cho người lớn và trẻ em.", 200);
        add("Bộ đồ ông già Noel người lớn", "Trang phục", 390_000, 450_000, "#b3202a",
                "Bộ đầy đủ: áo, quần, mũ, râu, thắt lưng, bao tay. Chất nhung dày.", 12);
        add("Áo len họa tiết tuần lộc", "Trang phục", 299_000, 0, "#2f7d55",
                "Áo len cổ tròn, họa tiết tuần lộc và bông tuyết, form unisex.", 28);
        add("Hộp bánh quy gừng (20 cái)", "Bánh kẹo", 149_000, 0, "#a8703a",
                "Bánh quy gừng hình người tuyết và cây thông, làm thủ công, hạn dùng 30 ngày.", 45);
        add("Gậy kẹo sọc đỏ trắng (túi 12)", "Bánh kẹo", 59_000, 0, "#d62839",
                "Kẹo gậy vị bạc hà, vừa ăn vừa treo cây thông trang trí.", 120);
    }

    private void add(String name, String cat, long price, long oldPrice, String color,
                     String desc, int stock) {
        int id = products.size() + 1;
        products.put(id, new Product(id, name, cat, price, oldPrice, color, desc, stock));
    }

    // ---------- Sản phẩm ----------

    /** Tất cả sản phẩm, kể cả sản phẩm đã ẩn (dùng cho trang quản trị). */
    public Collection<Product> products() { return products.values(); }

    /** Sản phẩm khách nhìn thấy được. */
    public List<Product> visibleProducts() {
        return products.values().stream().filter(p -> p.visible).toList();
    }

    /** Tìm theo mã, kể cả sản phẩm đã ẩn. */
    public Product product(int id) { return products.get(id); }

    /** Sản phẩm đang bán (chưa bị ẩn), hoặc null. */
    public Product visibleProduct(int id) {
        Product p = products.get(id);
        return p != null && p.visible ? p : null;
    }

    /** Danh mục có ít nhất một sản phẩm đang bán. */
    public List<String> categories() {
        return visibleProducts().stream().map(p -> p.category).distinct().toList();
    }

    /** Mọi danh mục đã từng dùng, để gợi ý khi quản trị viên nhập. */
    public List<String> allCategories() {
        return products.values().stream().map(p -> p.category).distinct().sorted().toList();
    }

    /** Tạo sản phẩm mới, trả về sản phẩm vừa tạo. */
    public synchronized Product createProduct(String name, String category, long price, long oldPrice,
                                              String description, int stock, boolean visible) {
        int id = products.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        Product p = new Product(id, name, category, price, oldPrice, Product.COLORS[id % Product.COLORS.length],
                description, stock);
        p.imageFile = "";
        p.visible = visible;
        p.addedOn = LocalDate.now();
        products.put(id, p);
        save();
        return p;
    }

    /** Cập nhật thông tin sản phẩm. imageFile = null nghĩa là giữ ảnh cũ. */
    public synchronized void updateProduct(Product p, String name, String category, long price, long oldPrice,
                                           String description, int stock, boolean visible, String imageFile) {
        p.name = name;
        p.category = category;
        p.price = price;
        p.oldPrice = oldPrice;
        p.description = description;
        p.setStock(stock);
        p.visible = visible;
        if (imageFile != null) p.imageFile = imageFile;
        save();
    }

    public synchronized void setImage(Product p, String imageFile) {
        p.imageFile = imageFile;
        save();
    }

    public synchronized void setVisible(Product p, boolean visible) {
        p.visible = visible;
        save();
    }

    public List<Product> search(String query, String category, String sort) {
        String q = query == null ? "" : query.trim().toLowerCase();
        Comparator<Product> order = switch (sort == null ? "" : sort) {
            case "price-asc" -> Comparator.comparingLong(p -> p.price);
            case "price-desc" -> Comparator.comparingLong((Product p) -> p.price).reversed();
            case "sale" -> Comparator.comparingInt(Product::discountPercent).reversed();
            case "new" -> Comparator.comparingInt((Product p) -> p.id).reversed();
            default -> Comparator.comparingInt(p -> p.id);
        };
        return visibleProducts().stream()
                .filter(p -> category == null || category.isBlank() || p.category.equals(category))
                .filter(p -> q.isEmpty() || p.name.toLowerCase().contains(q)
                        || p.description.toLowerCase().contains(q))
                .sorted(order)
                .toList();
    }

    public List<Product> onSale(int limit) {
        return search(null, null, "sale").stream().filter(p -> p.discountPercent() > 0).limit(limit).toList();
    }

    /** Số lượng đã bán của mỗi sản phẩm (không tính đơn đã hủy). */
    public Map<Integer, Integer> soldCounts() {
        Map<Integer, Integer> sold = new HashMap<>();
        for (Order o : orders.values()) {
            if (o.status() == OrderStatus.CANCELLED) continue;
            for (Order.Line l : o.quote().lines()) sold.merge(l.product().id, l.qty(), Integer::sum);
        }
        return sold;
    }

    public synchronized void setStock(Product p, int qty) {
        p.setStock(qty);
        save();
    }

    // ---------- Giỏ hàng & đặt hàng ----------

    /** Tính tiền cho giỏ hàng (productId -> số lượng). */
    public Order.Quote quote(Map<Integer, Integer> cart, String coupon) {
        List<Order.Line> lines = new ArrayList<>();
        for (var e : cart.entrySet()) {
            Product p = products.get(e.getKey());
            if (p != null && p.visible && e.getValue() > 0) lines.add(new Order.Line(p, e.getValue()));
        }
        int percent = coupon == null ? 0 : COUPONS.getOrDefault(coupon, 0);
        long subtotal = lines.stream().mapToLong(Order.Line::total).sum();
        long discount = subtotal * percent / 100;
        long shipping = subtotal == 0 || subtotal - discount >= FREE_SHIP_FROM ? 0 : SHIPPING_FEE;
        return quoteOf(lines, percent > 0 ? coupon : null, discount, shipping);
    }

    private static Order.Quote quoteOf(List<Order.Line> lines, String coupon, long discount, long shipping) {
        long subtotal = lines.stream().mapToLong(Order.Line::total).sum();
        return new Order.Quote(List.copyOf(lines), subtotal, coupon, discount, shipping, subtotal - discount + shipping);
    }

    /** Đặt hàng: kiểm tra và trừ tồn kho trong một bước. Ném IllegalStateException nếu thiếu hàng. */
    public synchronized Order placeOrder(Order.Quote quote, String name, String phone, String address, String note) {
        if (quote.lines().isEmpty()) throw new IllegalStateException("Giỏ hàng đang trống.");
        for (Order.Line l : quote.lines()) {
            if (!l.product().visible) {
                throw new IllegalStateException("\"" + l.name() + "\" đã ngừng bán. Hãy xóa khỏi giỏ hàng rồi đặt lại.");
            }
            if (l.qty() > l.product().getStock()) {
                throw new IllegalStateException("\"" + l.product().name + "\" chỉ còn "
                        + l.product().getStock() + " sản phẩm. Hãy giảm số lượng rồi đặt lại.");
            }
        }
        quote.lines().forEach(l -> l.product().take(l.qty()));
        LocalDateTime now = LocalDateTime.now();
        Order o = new Order(++orderSeq, name, phone, address, note, quote, now,
                List.of(new Order.Event(OrderStatus.PENDING, now)));
        orders.put(o.id(), o);
        save();
        return o;
    }

    // ---------- Xử lý đơn ----------

    public Order order(int id) { return orders.get(id); }

    /** Đơn hàng của khách: phải khớp cả mã đơn lẫn số điện thoại. */
    public Order orderFor(int id, String phone) {
        Order o = orders.get(id);
        return o != null && phone != null && o.phone().equals(normalizePhone(phone)) ? o : null;
    }

    public static String normalizePhone(String phone) {
        return phone == null ? "" : phone.replaceAll("[\\s.\\-]", "");
    }

    /** Chuyển đơn sang bước tiếp theo. */
    public synchronized boolean advance(Order o) {
        OrderStatus next = o.status().next();
        if (next == null) return false;
        o.setStatus(next);
        save();
        return true;
    }

    /** Hủy đơn và trả hàng về kho. */
    public synchronized boolean cancel(Order o) {
        if (!o.status().isOpen()) return false;
        o.quote().lines().forEach(l -> l.product().take(-l.qty()));
        o.setStatus(OrderStatus.CANCELLED);
        save();
        return true;
    }

    public Collection<Order> orders() { return orders.values(); }

    public List<Order> findOrders(OrderStatus status, String query) {
        String q = query == null ? "" : query.trim().toLowerCase().replace("#", "");
        return orders.values().stream()
                .filter(o -> status == null || o.status() == status)
                .filter(o -> q.isEmpty() || String.valueOf(o.id()).contains(q)
                        || o.name().toLowerCase().contains(q) || o.phone().contains(q))
                .toList();
    }

    public Map<OrderStatus, Long> countByStatus() {
        Map<OrderStatus, Long> m = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) m.put(s, 0L);
        orders.values().forEach(o -> m.merge(o.status(), 1L, Long::sum));
        return m;
    }

    public long ordersToday() {
        LocalDate today = LocalDate.now();
        return orders.values().stream().filter(o -> o.createdAt().toLocalDate().equals(today)).count();
    }

    /** Doanh thu của các đơn chưa bị hủy. */
    public long revenue() {
        return orders.values().stream().filter(o -> o.status() != OrderStatus.CANCELLED)
                .mapToLong(o -> o.quote().total()).sum();
    }

    public synchronized int latestOrderId() { return orderSeq; }

    // ---------- Lưu / đọc file ----------
    // orders.txt: mỗi dòng một đơn, các trường cách nhau bằng tab, mỗi trường được mã hóa URL.

    private static String enc(Object v) { return URLEncoder.encode(String.valueOf(v), StandardCharsets.UTF_8); }

    private static String dec(String v) { return URLDecoder.decode(v, StandardCharsets.UTF_8); }

    private void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (Order o : orders.values()) {
                String items = o.quote().lines().stream()
                        .map(l -> l.product().id + ":" + l.qty() + ":" + l.price() + ":" + enc(l.name()))
                        .collect(Collectors.joining(","));
                String history = o.history().stream()
                        .map(e -> e.status().name() + "@" + e.at()).collect(Collectors.joining(","));
                sb.append(String.join("\t", enc(o.id()), enc(o.createdAt()), enc(o.name()), enc(o.phone()),
                        enc(o.address()), enc(o.note()), enc(o.quote().coupon() == null ? "" : o.quote().coupon()),
                        enc(o.quote().discount()), enc(o.quote().shipping()), enc(items), enc(history))).append('\n');
            }
            writeAtomically(ordersFile, sb.toString());

            StringBuilder ps = new StringBuilder();
            for (Product p : products.values()) {
                ps.append(String.join("\t", enc(p.id), enc(p.name), enc(p.category), enc(p.price), enc(p.oldPrice),
                        enc(p.color), enc(p.description), enc(p.getStock()), enc(p.imageFile == null ? "" : p.imageFile),
                        enc(p.visible), enc(p.addedOn == null ? "" : p.addedOn))).append('\n');
            }
            writeAtomically(productsFile, ps.toString());
            Files.deleteIfExists(stockFile); // đã gộp vào products.txt
        } catch (IOException e) {
            System.err.println("Không lưu được dữ liệu: " + e.getMessage());
        }
    }

    private static void writeAtomically(Path file, String content) throws IOException {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, content, StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private void load() throws IOException {
        if (Files.exists(productsFile)) {
            for (String line : Files.readAllLines(productsFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    String[] f = line.split("\t", -1);
                    int id = Integer.parseInt(dec(f[0]));
                    Product p = new Product(id, dec(f[1]), dec(f[2]), Long.parseLong(dec(f[3])), Long.parseLong(dec(f[4])),
                            dec(f[5]), dec(f[6]), Integer.parseInt(dec(f[7])));
                    p.imageFile = dec(f[8]);
                    p.visible = Boolean.parseBoolean(dec(f[9]));
                    String added = dec(f[10]);
                    p.addedOn = added.isEmpty() ? null : LocalDate.parse(added);
                    products.put(id, p);
                } catch (RuntimeException e) {
                    System.err.println("Bỏ qua dòng hỏng trong products.txt: " + e.getMessage());
                }
            }
        } else {
            seedProducts();
        }
        if (!Files.exists(productsFile) && Files.exists(stockFile)) {
            for (String line : Files.readAllLines(stockFile, StandardCharsets.UTF_8)) {
                String[] kv = line.split("=");
                if (kv.length != 2) continue;
                Product p = products.get(Http.toInt(kv[0], -1));
                if (p != null) p.setStock(Http.toInt(kv[1], p.getStock()));
            }
        }
        if (!Files.exists(ordersFile)) return;
        for (String line : Files.readAllLines(ordersFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            try {
                String[] f = line.split("\t", -1);
                List<Order.Line> lines = new ArrayList<>();
                for (String it : dec(f[9]).split(",")) {
                    String[] pq = it.split(":");
                    Product p = products.get(Http.toInt(pq[0], -1));
                    if (p == null) continue;
                    int qty = Http.toInt(pq[1], 0);
                    // Đơn cũ (trước khi lưu giá) chỉ có "mã:số lượng"
                    lines.add(pq.length >= 4 ? new Order.Line(p, dec(pq[3]), Long.parseLong(pq[2]), qty)
                                             : new Order.Line(p, qty));
                }
                List<Order.Event> history = new ArrayList<>();
                for (String ev : dec(f[10]).split(",")) {
                    String[] sa = ev.split("@");
                    history.add(new Order.Event(OrderStatus.valueOf(sa[0]), LocalDateTime.parse(sa[1])));
                }
                String coupon = dec(f[6]);
                Order o = new Order(Integer.parseInt(dec(f[0])), dec(f[2]), dec(f[3]), dec(f[4]), dec(f[5]),
                        quoteOf(lines, coupon.isEmpty() ? null : coupon, Long.parseLong(dec(f[7])),
                                Long.parseLong(dec(f[8]))),
                        LocalDateTime.parse(dec(f[1])), history);
                orders.put(o.id(), o);
                orderSeq = Math.max(orderSeq, o.id());
            } catch (RuntimeException e) {
                System.err.println("Bỏ qua dòng hỏng trong orders.txt: " + e.getMessage());
            }
        }
    }
}
