package backend.config;

import backend.entity.Category;
import backend.entity.Product;
import backend.entity.User;
import backend.entity.Voucher;
import backend.repository.CategoryRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import backend.repository.VoucherRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail("admin@techshop.vn").isEmpty()) {
                User admin = new User();
                admin.setName("TechShop Admin");
                admin.setEmail("admin@techshop.vn");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setPhone("0900000001");
                admin.setAddress("TechShop HQ, TP. Hồ Chí Minh");
                admin.setRole("admin");
                admin.setLocked(false);
                admin.setCreatedAt(LocalDateTime.now());
                admin.setUpdatedAt(LocalDateTime.now());
                userRepository.save(admin);
            }
        };
    }

    @Bean
    CommandLineRunner seedVouchers(VoucherRepository voucherRepository) {
        return args -> {
            if (voucherRepository.count() == 0) {
                LocalDateTime expiry = LocalDateTime.now().plusYears(1);
                List<Voucher> defaults = List.of(
                        createVoucher("FREESHIP", "Miễn phí vận chuyển", "Giảm 30.000đ phí vận chuyển cho mọi đơn hàng", "FREESHIP", BigDecimal.valueOf(30000), BigDecimal.valueOf(30000), BigDecimal.ZERO, expiry),
                        createVoucher("TECH20K", "Giảm 20.000đ", "Áp dụng cho đơn hàng từ 150.000đ", "FIXED", BigDecimal.valueOf(20000), BigDecimal.valueOf(20000), BigDecimal.valueOf(150000), expiry),
                        createVoucher("WELCOME10", "Giảm 10% tối đa 50.000đ", "Ưu đãi thành viên TechShop cho mọi đơn hàng", "PERCENT", BigDecimal.valueOf(10), BigDecimal.valueOf(50000), BigDecimal.ZERO, expiry),
                        createVoucher("TECH50K", "Giảm 50.000đ", "Áp dụng cho đơn hàng từ 500.000đ", "FIXED", BigDecimal.valueOf(50000), BigDecimal.valueOf(50000), BigDecimal.valueOf(500000), expiry)
                );
                voucherRepository.saveAll(defaults);
            }
        };
    }

    @Bean
    CommandLineRunner seedTechCatalog(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0 && productRepository.count() == 0) {
                Category cat1 = saveCategory(categoryRepository, "Điện thoại", "iPhone, Samsung Galaxy, Xiaomi, OPPO, Realme chính hãng bảo hành 12-24 tháng", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116320/techshop/categories/cat_01.webp");
                Category cat2 = saveCategory(categoryRepository, "Laptop & Máy tính xách tay", "MacBook, Laptop Gaming, Laptop Văn phòng, Ultrabook mỏng nhẹ hiệu năng cao", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116321/techshop/categories/cat_02.webp");
                Category cat3 = saveCategory(categoryRepository, "Máy tính bảng", "iPad, Samsung Galaxy Tab, Xiaomi Pad màn hình sắc nét hỗ trợ bút cảm ứng", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116323/techshop/categories/cat_03.webp");
                Category cat4 = saveCategory(categoryRepository, "Đồng hồ thông minh", "Apple Watch, Samsung Watch, Huawei Watch, Garmin theo dõi sức khỏe & thể thao", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116324/techshop/categories/cat_04.webp");
                Category cat5 = saveCategory(categoryRepository, "Tai nghe & Âm thanh", "Tai nghe Bluetooth (AirPods, Sony), tai nghe chụp tai chống ồn, loa JBL, Marshall", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116326/techshop/categories/cat_05.webp");
                Category cat6 = saveCategory(categoryRepository, "Phụ kiện điện thoại & Tablet", "Củ sạc nhanh GaN, cáp sạc, pin dự phòng từ tính, ốp lưng MagSafe, kính cường lực", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116327/techshop/categories/cat_06.webp");
                Category cat7 = saveCategory(categoryRepository, "Phụ kiện Laptop & PC", "Chuột không dây, bàn phím cơ, balo chống sốc, giá đỡ tản nhiệt, Hub USB-C", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116331/techshop/categories/cat_07.jpg");
                Category cat8 = saveCategory(categoryRepository, "Linh kiện & Lưu trữ", "Ổ cứng SSD NVMe, RAM DDR5, thẻ nhớ tốc độ cao, USB, màn hình máy tính", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116335/techshop/categories/cat_08.jpg");
                Category cat9 = saveCategory(categoryRepository, "Thiết bị mạng", "Bộ phát Wi-Fi 6 (Router), Wi-Fi Mesh, bộ kích sóng, cáp mạng LAN Cat6A", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116340/techshop/categories/cat_09.jpg");
                Category cat10 = saveCategory(categoryRepository, "Nhà thông minh", "Camera an ninh Wi-Fi, ổ cắm thông minh, đèn thông minh, robot hút bụi, loa thông minh", "https://res.cloudinary.com/db1geruuv/image/upload/v1796116344/techshop/categories/cat_10.jpg");

                List<Product> products = List.of(
                createProduct(cat1, "iPhone 16 Pro Max 256GB", "Khung Titan siêu bền, chip Apple A18 Pro, camera Fusion 48MP quay 4K 120fps, nút Điều khiển Camera.", 29990000L, 8, 4.9f, 38, 45, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116347/techshop/products/prod_01.webp", "TechShop Apple Flagship", "Giao 2h nội thành"),
                createProduct(cat1, "Samsung Galaxy S24 Ultra 5G 256GB", "Tích hợp bút S-Pen, Galaxy AI thông minh, Snapdragon 8 Gen 3 for Galaxy, camera Zoom 100x.", 26490000L, 12, 4.9f, 44, 52, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116348/techshop/products/prod_02.webp", "Samsung Official Store", "1-2 ngày"),
                createProduct(cat1, "Xiaomi 14 Ultra 5G 512GB", "Hệ thống 4 camera Leica Summilux 50MP, màn hình AMOLED LTPO 120Hz, sạc nhanh HyperCharge 90W.", 21990000L, 10, 4.8f, 19, 30, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116349/techshop/products/prod_03.webp", "Xiaomi Flagship Store", "1-2 ngày"),
                createProduct(cat1, "OPPO Find X7 5G 256GB", "Camera chân dung Hasselblad sắc nét, chip Dimensity 9300 mạnh mẽ, sạc siêu nhanh SuperVOOC 100W.", 17490000L, 7, 4.7f, 15, 36, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116351/techshop/products/prod_04.webp", "OPPO Official Mall", "2 ngày"),
                createProduct(cat1, "Realme GT 6 5G 256GB", "Màn hình AMOLED độ sáng kỷ lục 6000 nits, pin lớn 5500mAh kèm sạc nhanh 120W.", 11990000L, 15, 4.8f, 29, 65, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116353/techshop/products/prod_05.webp", "Realme Authorized Shop", "2 ngày"),
                createProduct(cat2, "MacBook Air M3 13 inch 16GB/256GB", "Thiết kế nhôm nguyên khối mỏng 11.3mm, chip Apple M3 8 nhân GPU, thời lượng pin lên đến 18 giờ.", 26990000L, 6, 4.9f, 31, 28, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116358/techshop/products/prod_06.jpg", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat2, "MacBook Pro 14 M3 Pro 18GB/512GB", "Màn hình Liquid Retina XDR 120Hz siêu nét, hiệu năng đồ họa chuyên nghiệp, cổng HDMI & MagSafe 3.", 45990000L, 5, 5.0f, 12, 16, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116360/techshop/products/prod_07.webp", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat2, "Laptop Gaming ASUS ROG Strix G16 RTX 4060", "Intel Core i7-13650HX, GPU RTX 4060 8GB, màn hình 165Hz ROG Nebula, hệ thống tản nhiệt 3 quạt.", 33490000L, 10, 4.8f, 24, 22, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116362/techshop/products/prod_08.webp", "ASUS ROG Official", "2-3 ngày"),
                createProduct(cat2, "Ultrabook Lenovo ThinkPad X1 Carbon Gen 11", "Laptop doanh nhân siêu nhẹ 1.12kg, đạt chuẩn bền quân đội MIL-STD 810H, bảo mật vân tay & màn trập.", 31900000L, 8, 4.9f, 11, 18, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116364/techshop/products/prod_09.webp", "Lenovo ThinkStore", "2-3 ngày"),
                createProduct(cat2, "Laptop Văn Phòng Dell XPS 13 9340 Core Ultra", "Viền màn hình InfinityEdge siêu mỏng, vỏ nhôm CNC cao cấp, RAM 16GB LPDDR5x, SSD 512GB.", 34990000L, 11, 4.8f, 17, 20, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116366/techshop/products/prod_10.webp", "Dell Premier Partner", "2 ngày"),
                createProduct(cat3, "iPad Pro M4 11 inch Wi-Fi 256GB", "Màn hình Tandem OLED Ultra Retina XDR, chip Apple M4 siêu mạnh, thân máy mỏng chỉ 5.3mm.", 27490000L, 5, 5.0f, 22, 25, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116371/techshop/products/prod_11.jpg", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat3, "iPad Air M2 11 inch Wi-Fi 128GB", "Chip Apple M2 mạnh mẽ cho học tập và sáng tạo, hỗ trợ Apple Pencil Pro và Magic Keyboard.", 16490000L, 7, 4.9f, 35, 40, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116373/techshop/products/prod_12.webp", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat3, "Samsung Galaxy Tab S9 Ultra 5G 256GB", "Màn hình Dynamic AMOLED 2X khổng lồ 14.6 inch 120Hz, kháng nước IP68, tặng kèm bút S-Pen.", 24990000L, 12, 4.8f, 14, 19, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116375/techshop/products/prod_13.webp", "Samsung Official Store", "2 ngày"),
                createProduct(cat3, "Samsung Galaxy Tab S9 FE Wi-Fi 128GB", "Màn hình 90Hz Vision Booster, pin bền 8000mAh, kèm bút S-Pen tiện lợi cho ghi chú học tập.", 9490000L, 14, 4.7f, 42, 55, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116378/techshop/products/prod_14.webp", "Samsung Official Store", "1-2 ngày"),
                createProduct(cat3, "Xiaomi Pad 6S Pro 12.4 inch 8GB/256GB", "Màn hình 3K 144Hz tỉ lệ 3:2, chip Snapdragon 8 Gen 2, sạc siêu tốc HyperCharge 120W.", 12990000L, 10, 4.8f, 27, 34, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116383/techshop/products/prod_15.jpg", "Xiaomi Flagship Store", "2 ngày"),
                createProduct(cat4, "Apple Watch Series 10 GPS 42mm", "Thiết kế mỏng nhất từ trước đến nay, màn hình OLED góc nhìn rộng, theo dõi điện tâm đồ & giấc ngủ.", 10690000L, 6, 4.9f, 33, 48, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116389/techshop/products/prod_16.png", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat4, "Apple Watch Ultra 2 Titanium 49mm", "Vỏ Titanium chuẩn hàng không vũ trụ, độ sáng 3000 nits, GPS hai tần số siêu chính xác, pin 72h.", 21990000L, 5, 5.0f, 16, 22, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116392/techshop/products/prod_17.webp", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat4, "Samsung Galaxy Watch 7 44mm Bluetooth", "Cảm biến BioActive thế hệ mới, Galaxy AI chấm điểm năng lượng, hỗ trợ đo thành phần cơ thể.", 7290000L, 12, 4.8f, 41, 60, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116396/techshop/products/prod_18.png", "Samsung Official Store", "1-2 ngày"),
                createProduct(cat4, "Huawei Watch GT 5 Pro 46mm Titanium", "Kính Sapphire chống trầy, thời lượng pin ấn tượng 14 ngày, hỗ trợ phân tích chạy bộ & bản đồ sân golf.", 7990000L, 9, 4.9f, 29, 45, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116401/techshop/products/prod_19.jpg", "Huawei Smart Wear", "2 ngày"),
                createProduct(cat4, "Garmin Forerunner 265 AMOLED", "Đồng hồ chuyên dụng cho chạy bộ & ba môn phối hợp, màn hình cảm ứng AMOLED, pin 13 ngày.", 11490000L, 5, 4.9f, 25, 30, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116406/techshop/products/prod_20.jpg", "Garmin Tech Store", "2 ngày"),
                createProduct(cat5, "Tai nghe Apple AirPods Pro 2 USB-C", "Chống ồn chủ động ANC gấp đôi, Âm thanh thích ứng thông minh, chip H2 và hộp sạc MagSafe USB-C.", 5790000L, 8, 4.9f, 84, 90, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116409/techshop/products/prod_21.webp", "TechShop Apple Flagship", "Giao 2h nội thành"),
                createProduct(cat5, "Tai nghe chụp tai Sony WH-1000XM5 ANC", "8 micro khử ồn hàng đầu thế giới, driver 30mm cho âm thanh Hi-Res Audio, pin 30 giờ sạc nhanh PD.", 7490000L, 12, 4.9f, 37, 42, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116557/techshop/products/prod_22.jpg", "Sony Audio Center", "1-2 ngày"),
                createProduct(cat5, "Tai nghe chụp tai Apple AirPods Max USB-C", "Thiết kế nhôm anodized cao cấp, âm thanh không gian Spatial Audio theo dõi chuyển động đầu.", 12990000L, 7, 4.8f, 19, 25, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116413/techshop/products/prod_23.webp", "TechShop Apple Flagship", "1-2 ngày"),
                createProduct(cat5, "Loa Bluetooth JBL Charge 5 Chống Nước", "Âm thanh JBL Original Pro 40W mạnh mẽ, chuẩn chống bụi nước IP67, tích hợp sạc ngược 7500mAh.", 3390000L, 10, 4.9f, 62, 75, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116417/techshop/products/prod_24.jpg", "JBL Official Mall", "1-2 ngày"),
                createProduct(cat5, "Loa Bluetooth Marshall Emberton II", "Âm thanh đa hướng True Stereophonic 360°, pin 30 giờ, thiết kế da vinyl và lưới kim loại biểu tượng.", 3990000L, 9, 4.9f, 46, 50, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116626/techshop/products/prod_25.jpg", "Marshall Audio VN", "2 ngày"),
                createProduct(cat6, "Củ Sạc Nhanh Anker Nano II 65W GaN", "Công nghệ GaN II siêu nhỏ gọn, 2 cổng USB-C + 1 USB-A sạc nhanh đồng thời cho Laptop và điện thoại.", 790000L, 15, 4.9f, 128, 150, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116424/techshop/products/prod_26.webp", "Anker Official Store", "Giao 2h nội thành"),
                createProduct(cat6, "Cáp Sạc Nhanh Baseus Type-C to C 100W 2m", "Dây dù bện mật độ cao chống gãy gập, tích hợp chip E-Marker sạc an toàn cho MacBook và iPad.", 165000L, 20, 4.8f, 195, 240, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116429/techshop/products/prod_27.jpg", "Baseus Flagship", "1-2 ngày"),
                createProduct(cat6, "Pin Sạc Dự Phòng Anker MagGo 10000mAh Qi2", "Sạc không dây từ tính chuẩn Qi2 15W, màn hình LCD hiển thị phần trăm pin và chân đế gập tiện lợi.", 1450000L, 10, 4.9f, 67, 85, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116431/techshop/products/prod_28.webp", "Anker Official Store", "1-2 ngày"),
                createProduct(cat6, "Ốp Lưng MagSafe Spigen Ultra Hybrid", "Mặt lưng Polycarbonate trong suốt chống ố vàng, vòng nam châm MagFit hít chắc chắn phụ kiện.", 520000L, 12, 4.8f, 91, 130, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116433/techshop/products/prod_29.webp", "Spigen Authentic VN", "1-2 ngày"),
                createProduct(cat6, "Kính Cường Lực JCPAL 9H Chống Nhìn Trộm", "Độ cứng 9H chịu lực tốt, lớp phủ nano hạn chế vân tay và góc nhìn riêng tư 28°, kèm khung tự dán.", 240000L, 18, 4.7f, 143, 200, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116438/techshop/products/prod_30.jpg", "JCPAL Accessories", "1-2 ngày"),
                createProduct(cat7, "Chuột Không Dây Logitech MX Master 3S", "Cảm biến 8000 DPI dùng được trên mặt kính, con lăn điện từ MagSpeed siêu êm, kết nối 3 thiết bị.", 2390000L, 10, 5.0f, 58, 70, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116444/techshop/products/prod_31.jpg", "Logitech Official Mall", "1-2 ngày"),
                createProduct(cat7, "Bàn Phím Cơ Keychron K2 Pro QMK/VIA", "Layout 75% gọn gàng, hỗ trợ Hotswap, Keycap PBT Double-shot, kết nối Bluetooth 5.1 & dây Type-C.", 2190000L, 12, 4.9f, 52, 64, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116449/techshop/products/prod_32.jpg", "Keychron Vietnam", "1-2 ngày"),
                createProduct(cat7, "Balo Chống Sốc Tomtoc Premium 16 inch", "Công nghệ CornerArmor bảo vệ góc 360°, vải tái chế chống thấm nước, ngăn phụ kiện khoa học.", 1390000L, 8, 4.9f, 34, 55, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116455/techshop/products/prod_33.jpg", "Tomtoc Official Store", "2 ngày"),
                createProduct(cat7, "Giá Đỡ Tản Nhiệt Laptop Nhôm HyperStand", "Hợp kim nhôm CNC nguyên khối chịu tải 10kg, 6 nấc chỉnh độ cao chuẩn công thái học chống mỏi cổ.", 380000L, 20, 4.8f, 89, 120, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116562/techshop/products/prod_34.jpg", "TechShop Gear Lab", "1-2 ngày"),
                createProduct(cat7, "Hub Chuyển Đổi Ugreen USB-C 7 Trong 1", "Mở rộng HDMI 4K 60Hz, sạc nhanh PD 100W, đầu đọc thẻ SD/TF tốc độ cao và 2 cổng USB 3.0.", 690000L, 15, 4.8f, 76, 110, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116461/techshop/products/prod_35.jpg", "Ugreen Flagship Mall", "1-2 ngày"),
                createProduct(cat8, "Ổ Cứng SSD Samsung 990 PRO 1TB NVMe M.2", "Chuẩn PCIe Gen 4.0 x4 tốc độ đọc 7450 MB/s, ghi 6900 MB/s tối ưu cho gaming 4K & dựng video.", 2890000L, 10, 5.0f, 49, 60, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116467/techshop/products/prod_36.jpg", "Samsung Memory VN", "1-2 ngày"),
                createProduct(cat8, "RAM Kingston Fury Beast 16GB DDR5 5600MHz", "Tản nhiệt nhôm low-profile, hỗ trợ ép xung Intel XMP 3.0 ổn định cho hệ thống PC & Workstation.", 1350000L, 8, 4.8f, 41, 80, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116473/techshop/products/prod_37.jpg", "Kingston Official", "1-2 ngày"),
                createProduct(cat8, "Thẻ Nhớ SanDisk Extreme PRO MicroSD 128GB", "Tốc độ đọc lên tới 200MB/s, chuẩn U3/V30/A2 chuyên dụng cho Action Cam, Drone và Flycam 4K.", 420000L, 15, 4.9f, 102, 140, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116479/techshop/products/prod_38.jpg", "SanDisk Flagship Store", "1-2 ngày"),
                createProduct(cat8, "USB SanDisk Ultra Luxe 128GB 2 Đầu Type-C/A", "Vỏ kim loại sang trọng, hai đầu cắm Type-C và USB-A tốc độ truyền tải 400MB/s tiện lợi.", 360000L, 12, 4.8f, 118, 160, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116484/techshop/products/prod_39.jpg", "SanDisk Flagship Store", "1-2 ngày"),
                createProduct(cat8, "Màn Hình Dell UltraSharp U2724D 27 inch QHD", "Tấm nền IPS Black độ tương phản 2000:1, tần số quét 120Hz, chuẩn màu 98% DCI-P3 bảo vệ mắt.", 11990000L, 7, 4.9f, 18, 22, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116489/techshop/products/prod_40.png", "Dell Premier Partner", "2-3 ngày"),
                createProduct(cat9, "Router Wi-Fi 6 ASUS RT-AX55 AX1800", "Tốc độ băng tần kép 1800Mbps, công nghệ OFDMA & MU-MIMO giảm độ trễ, hỗ trợ AiMesh mở rộng sóng.", 1690000L, 14, 4.8f, 39, 50, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116494/techshop/products/prod_41.jpg", "ASUS Network Store", "1-2 ngày"),
                createProduct(cat9, "Router Wi-Fi 6 TP-Link Archer AX73 AX5400", "Trang bị 6 ăng-ten công suất cao, băng thông 5400Mbps chịu tải đồng thời hơn 150 thiết bị.", 2590000L, 10, 4.9f, 31, 42, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116500/techshop/products/prod_42.jpg", "TP-Link Official Mall", "1-2 ngày"),
                createProduct(cat9, "Bộ Kích Sóng Wi-Fi 6 TP-Link RE505X AX1500", "Loại bỏ vùng chết Wi-Fi trong nhà nhiều tầng, có cổng Gigabit Ethernet biến thành điểm phát AP.", 890000L, 12, 4.8f, 53, 75, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116505/techshop/products/prod_43.jpg", "TP-Link Official Mall", "1-2 ngày"),
                createProduct(cat9, "Cáp Mạng LAN Ugreen Cat6A 5M Bọc Vải Dù", "Băng thông truyền dẫn 10Gbps ổn định, lõi đồng nguyên chất và đầu RJ45 mạ vàng chống nhiễu.", 145000L, 15, 4.9f, 164, 220, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116510/techshop/products/prod_44.jpg", "Ugreen Flagship Mall", "1-2 ngày"),
                createProduct(cat9, "Hệ Thống Wi-Fi Mesh TP-Link Deco X50 (2 Pack)", "Phủ sóng mượt mà lên tới 420m², chuyển vùng liền mạch AI-Driven Mesh cho biệt thự & văn phòng.", 3690000L, 11, 4.9f, 24, 35, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116515/techshop/products/prod_45.jpg", "TP-Link Official Mall", "2 ngày"),
                createProduct(cat10, "Camera An Ninh Wi-Fi Tapo C210 2K 3MP", "Quay quét 360° ngang, độ phân giải 2K sắc nét, phát hiện chuyển động AI và đàm thoại 2 chiều.", 590000L, 16, 4.9f, 96, 110, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116520/techshop/products/prod_46.jpg", "Tapo Smart Home VN", "1-2 ngày"),
                createProduct(cat10, "Ổ Cắm Thông Minh Tapo P110 Đo Điện Năng", "Bật tắt từ xa qua ứng dụng điện thoại, hẹn giờ tự động và thống kê điện năng tiêu thụ chi tiết.", 290000L, 10, 4.8f, 88, 140, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116526/techshop/products/prod_47.jpg", "Tapo Smart Home VN", "1-2 ngày"),
                createProduct(cat10, "Bóng Đèn Thông Minh LED RGB Smart Bulb E27", "Tùy chỉnh 16 triệu màu và nhiệt độ màu từ 2500K-6500K, đồng bộ giọng nói Google Assistant/Alexa.", 340000L, 12, 4.8f, 74, 130, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116566/techshop/products/prod_48.jpg", "SmartHome Hub VN", "1-2 ngày"),
                createProduct(cat10, "Robot Hút Bụi Lau Nhà Roborock Q8 Max", "Lực hút cực mạnh 5500Pa, chổi kép DuoRoller chống rối tóc, điều hướng LiDAR lập bản đồ 3D.", 9490000L, 15, 4.9f, 21, 24, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116533/techshop/products/prod_49.jpg", "Roborock Flagship VN", "2 ngày"),
                createProduct(cat10, "Loa Thông Minh Apple HomePod Mini", "Trung tâm điều khiển nhà thông minh Apple HomeKit, âm thanh 360° ấn tượng, trợ lý ảo Siri.", 2390000L, 9, 4.9f, 32, 45, "https://res.cloudinary.com/db1geruuv/image/upload/v1796116536/techshop/products/prod_50.webp", "TechShop Apple Flagship", "1-2 ngày")
                );
                productRepository.saveAll(products);
            }
        };
    }

    private Category saveCategory(CategoryRepository repo, String name, String description, String icon) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setIcon(icon);
        return repo.save(category);
    }

    private Product createProduct(
            Category category, String name, String description,
            long price, int discount, float rating, int sold, int stock,
            String image, String shopName, String eta) {
        Product p = new Product();
        p.setCategory(category);
        p.setName(name);
        p.setDescription(description);
        p.setPrice(BigDecimal.valueOf(price));
        p.setDiscount(discount);
        p.setRating(rating);
        p.setSold(sold);
        p.setStock(stock);
        p.setImage(image);
        p.setShopName(shopName);
        p.setEta(eta);
        return p;
    }

    private Voucher createVoucher(
            String code, String title, String description, String type,
            BigDecimal value, BigDecimal maxDiscount, BigDecimal minOrder, LocalDateTime expiresAt) {
        Voucher v = new Voucher();
        v.setCode(code);
        v.setTitle(title);
        v.setDescription(description);
        v.setDiscountType(type);
        v.setDiscountValue(value);
        v.setMaxDiscountAmount(maxDiscount);
        v.setMinOrderValue(minOrder);
        v.setUsageLimit(1000);
        v.setUsedCount(0);
        v.setActive(true);
        v.setExpiresAt(expiresAt);
        return v;
    }
}
