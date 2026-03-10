package com.electrozone.api.config;

import com.electrozone.api.entity.*;
import com.electrozone.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping...");
            return;
        }

        log.info("🌱 Seeding database with initial data...");

        // --- Admin User ---
        User admin = User.builder()
                .fullName("ElectroZone Admin")
                .email("admin@electrozone.com")
                .password(passwordEncoder.encode("Admin@123"))
                .phone("+91-9876543210")
                .role(User.Role.SUPER_ADMIN)
                .isActive(true)
                .emailVerified(true)
                .build();
        userRepository.save(admin);

        // --- Test Customer ---
        User customer = User.builder()
                .fullName("John Doe")
                .email("john@example.com")
                .password(passwordEncoder.encode("User@123"))
                .phone("+91-9876543211")
                .role(User.Role.CUSTOMER)
                .isActive(true)
                .emailVerified(true)
                .build();
        userRepository.save(customer);

        // --- Brands ---
        Brand apple = saveBrand("Apple", "apple", "Premium consumer electronics and software");
        Brand samsung = saveBrand("Samsung", "samsung", "Leading electronics manufacturer");
        Brand sony = saveBrand("Sony", "sony", "Electronics and entertainment conglomerate");
        Brand dell = saveBrand("Dell", "dell", "Computer hardware and technology");
        Brand hp = saveBrand("HP", "hp", "Computing and printing technology");
        Brand lenovo = saveBrand("Lenovo", "lenovo", "PC and smart devices manufacturer");
        Brand asus = saveBrand("Asus", "asus", "Motherboards and computing hardware");
        Brand lg = saveBrand("LG", "lg", "Electronics and home appliances");
        Brand oneplus = saveBrand("OnePlus", "oneplus", "Premium Android smartphones");
        Brand jbl = saveBrand("JBL", "jbl", "Audio equipment and speakers");

        // --- Categories ---
        Category phones = saveCategory("Mobile Phones", "mobile-phones", "Smartphones and feature phones", "smartphone",
                1, null);
        Category laptops = saveCategory("Laptops", "laptops", "Notebooks and ultrabooks", "laptop", 2, null);
        Category monitors = saveCategory("Monitors", "monitors", "Desktop displays and panels", "monitor", 3, null);
        Category tablets = saveCategory("Tablets", "tablets", "Tablet computers and iPads", "tablet", 4, null);
        Category audio = saveCategory("Audio", "audio", "Headphones, speakers and sound", "headphones", 5, null);
        Category accessories = saveCategory("Accessories", "accessories", "Cables, chargers, cases", "cable", 6, null);
        Category gaming = saveCategory("Gaming", "gaming", "Gaming laptops, consoles and gear", "gamepad", 7, null);
        Category wearables = saveCategory("Wearables", "wearables", "Smartwatches and fitness trackers", "watch", 8,
                null);

        // Sub-categories
        saveCategory("Android Phones", "android-phones", "Android smartphones", "android", 1, phones);
        saveCategory("iPhones", "iphones", "Apple iPhones", "apple", 2, phones);
        saveCategory("Gaming Laptops", "gaming-laptops", "High-performance gaming laptops", "gamepad", 1, laptops);
        saveCategory("Ultrabooks", "ultrabooks", "Thin and light laptops", "laptop", 2, laptops);
        saveCategory("Business Laptops", "business-laptops", "Professional work laptops", "briefcase", 3, laptops);

        // --- Products ---

        // Phones
        Product iphone15 = saveProduct("iPhone 15 Pro Max", "iphone-15-pro-max",
                "The most powerful iPhone ever with A17 Pro chip",
                "Experience the ultimate in smartphone technology with the iPhone 15 Pro Max. Featuring the groundbreaking A17 Pro chip, a 48MP camera system with 5x optical zoom, titanium design, and up to 29 hours of video playback.",
                new BigDecimal("134900"), new BigDecimal("129900"), "APPLE-IP15PM-256",
                50, phones, apple, true,
                List.of(
                        spec("Display", "Screen Size", "6.7 inches Super Retina XDR"),
                        spec("Display", "Resolution", "2796 x 1290 pixels"),
                        spec("Performance", "Processor", "A17 Pro Chip"),
                        spec("Performance", "RAM", "8 GB"),
                        spec("Storage", "Internal", "256 GB"),
                        spec("Camera", "Main Camera", "48 MP + 12 MP + 12 MP"),
                        spec("Camera", "Front Camera", "12 MP TrueDepth"),
                        spec("Battery", "Capacity", "4441 mAh"),
                        spec("General", "OS", "iOS 17"),
                        spec("General", "Weight", "221 g")));

        saveProduct("Samsung Galaxy S24 Ultra", "samsung-galaxy-s24-ultra",
                "Galaxy AI-powered flagship with S Pen",
                "Unleash next-level creative freedom with Galaxy S24 Ultra. Powered by Galaxy AI, it features a built-in S Pen, 200MP camera, Snapdragon 8 Gen 3 processor, and a stunning 6.8-inch Dynamic AMOLED display.",
                new BigDecimal("129999"), new BigDecimal("119999"), "SAM-S24U-256",
                75, phones, samsung, true,
                List.of(
                        spec("Display", "Screen Size", "6.8 inches Dynamic AMOLED 2X"),
                        spec("Display", "Resolution", "3120 x 1440 pixels"),
                        spec("Performance", "Processor", "Snapdragon 8 Gen 3"),
                        spec("Performance", "RAM", "12 GB"),
                        spec("Storage", "Internal", "256 GB"),
                        spec("Camera", "Main Camera", "200 MP + 12 MP + 50 MP + 10 MP"),
                        spec("Camera", "Front Camera", "12 MP"),
                        spec("Battery", "Capacity", "5000 mAh"),
                        spec("General", "OS", "Android 14, One UI 6.1")));

        saveProduct("OnePlus 12", "oneplus-12",
                "Flagship killer with Hasselblad camera",
                "The OnePlus 12 combines Snapdragon 8 Gen 3, 100W SUPERVOOC charging, and a 4th Gen Hasselblad camera system for an unbeatable flagship experience.",
                new BigDecimal("64999"), new BigDecimal("59999"), "OP-12-256",
                100, phones, oneplus, true,
                List.of(
                        spec("Display", "Screen Size", "6.82 inches LTPO AMOLED"),
                        spec("Performance", "Processor", "Snapdragon 8 Gen 3"),
                        spec("Performance", "RAM", "12 GB"),
                        spec("Camera", "Main Camera", "50 MP + 64 MP + 48 MP"),
                        spec("Battery", "Capacity", "5400 mAh"),
                        spec("Battery", "Charging", "100W SUPERVOOC")));

        // Laptops
        saveProduct("MacBook Pro 16\" M3 Max", "macbook-pro-16-m3-max",
                "Pro performance with the M3 Max chip",
                "The most powerful MacBook Pro ever. With M3 Max chip, up to 128GB unified memory, Liquid Retina XDR display, all-day battery life, and advanced pro connectivity.",
                new BigDecimal("399900"), new BigDecimal("379900"), "APPLE-MBP16-M3MAX",
                25, laptops, apple, true,
                List.of(
                        spec("Display", "Screen Size", "16.2 inches Liquid Retina XDR"),
                        spec("Display", "Resolution", "3456 x 2234 pixels"),
                        spec("Performance", "Processor", "Apple M3 Max"),
                        spec("Performance", "RAM", "36 GB Unified Memory"),
                        spec("Storage", "SSD", "1 TB"),
                        spec("Battery", "Life", "Up to 22 hours"),
                        spec("General", "Weight", "2.14 kg"),
                        spec("Connectivity", "Ports", "3x Thunderbolt 4, HDMI, SD, MagSafe 3")));

        saveProduct("Dell XPS 15", "dell-xps-15",
                "Premium ultrabook with InfinityEdge display",
                "Dell XPS 15 with 13th Gen Intel Core i9, NVIDIA GeForce RTX 4060, 15.6\" 3.5K OLED display, and CNC machined aluminum chassis.",
                new BigDecimal("189990"), new BigDecimal("174990"), "DELL-XPS15-I9",
                40, laptops, dell, false,
                List.of(
                        spec("Display", "Screen Size", "15.6 inches 3.5K OLED"),
                        spec("Performance", "Processor", "Intel Core i9-13900H"),
                        spec("Performance", "RAM", "32 GB DDR5"),
                        spec("Performance", "GPU", "NVIDIA RTX 4060"),
                        spec("Storage", "SSD", "1 TB NVMe"),
                        spec("General", "Weight", "1.86 kg")));

        saveProduct("ASUS ROG Strix G16", "asus-rog-strix-g16",
                "Ultimate gaming laptop with RTX 4070",
                "Built for gaming glory with Intel Core i9, NVIDIA RTX 4070, 16\" 240Hz QHD display, and advanced cooling technology.",
                new BigDecimal("169990"), new BigDecimal("154990"), "ASUS-ROG-G16",
                35, gaming, asus, true,
                List.of(
                        spec("Display", "Screen Size", "16 inches QHD 240Hz"),
                        spec("Performance", "Processor", "Intel Core i9-13980HX"),
                        spec("Performance", "GPU", "NVIDIA RTX 4070 8GB"),
                        spec("Performance", "RAM", "32 GB DDR5"),
                        spec("Storage", "SSD", "1 TB PCIe 4.0"),
                        spec("General", "Weight", "2.5 kg")));

        // Monitors
        saveProduct("LG UltraGear 27\" 4K 144Hz", "lg-ultragear-27-4k",
                "Nano IPS gaming monitor",
                "LG 27GP95R UltraGear 27\" 4K UHD Nano IPS gaming monitor with 144Hz refresh rate, 1ms response time, HDMI 2.1, and NVIDIA G-SYNC Compatible.",
                new BigDecimal("54999"), new BigDecimal("47999"), "LG-27GP95R",
                60, monitors, lg, true,
                List.of(
                        spec("Display", "Screen Size", "27 inches"),
                        spec("Display", "Resolution", "3840 x 2160 (4K UHD)"),
                        spec("Display", "Panel Type", "Nano IPS"),
                        spec("Display", "Refresh Rate", "144 Hz"),
                        spec("Display", "Response Time", "1ms GtG"),
                        spec("Connectivity", "Ports", "2x HDMI 2.1, DisplayPort 1.4"),
                        spec("Display", "HDR", "VESA DisplayHDR 600")));

        saveProduct("Samsung Odyssey G9 49\"", "samsung-odyssey-g9-49",
                "Super ultra-wide curved gaming monitor",
                "Immerse yourself with the 49\" Dual QHD 1000R curved display. 240Hz refresh rate, 1ms response time, HDR1000, and Quantum Mini-LED technology.",
                new BigDecimal("149999"), new BigDecimal("129999"), "SAM-G9-49",
                20, monitors, samsung, true,
                List.of(
                        spec("Display", "Screen Size", "49 inches"),
                        spec("Display", "Resolution", "5120 x 1440 (Dual QHD)"),
                        spec("Display", "Panel Type", "Quantum Mini-LED VA"),
                        spec("Display", "Refresh Rate", "240 Hz"),
                        spec("Display", "Curvature", "1000R")));

        // Audio
        saveProduct("Sony WH-1000XM5", "sony-wh-1000xm5",
                "Industry-leading noise cancelling headphones",
                "The best noise cancelling headphones with Auto NC Optimizer, crystal clear hands-free calling, 30-hour battery, and exceptional comfort.",
                new BigDecimal("29990"), new BigDecimal("24990"), "SONY-WH1000XM5",
                120, audio, sony, true,
                List.of(
                        spec("Audio", "Driver", "30mm"),
                        spec("Audio", "ANC", "Industry-leading Noise Cancelling"),
                        spec("Battery", "Life", "30 hours"),
                        spec("Connectivity", "Bluetooth", "5.2 with LDAC"),
                        spec("General", "Weight", "250 g")));

        saveProduct("JBL Charge 5", "jbl-charge-5",
                "Portable Bluetooth speaker with powerbank",
                "Bold JBL Original Pro Sound with boosted bass, IP67 waterproof and dustproof, 20 hours of playtime, and built-in powerbank.",
                new BigDecimal("15999"), new BigDecimal("12999"), "JBL-CHARGE5",
                80, audio, jbl, false,
                List.of(
                        spec("Audio", "Wattage", "40W"),
                        spec("Audio", "Driver", "52mm woofer + 20mm tweeter"),
                        spec("Battery", "Life", "20 hours"),
                        spec("General", "IP Rating", "IP67"),
                        spec("Connectivity", "Bluetooth", "5.1")));

        // Tablets
        saveProduct("iPad Pro 12.9\" M2", "ipad-pro-12-9-m2",
                "The ultimate iPad with M2 chip",
                "iPad Pro 12.9\" with M2 chip, Liquid Retina XDR display, ProMotion 120Hz, 12MP Wide + 10MP Ultra Wide cameras, Thunderbolt, and Apple Pencil hover.",
                new BigDecimal("112900"), new BigDecimal("104900"), "APPLE-IPP129-M2",
                45, tablets, apple, true,
                List.of(
                        spec("Display", "Screen Size", "12.9 inches Liquid Retina XDR"),
                        spec("Performance", "Processor", "Apple M2"),
                        spec("Performance", "RAM", "8 GB"),
                        spec("Storage", "Internal", "256 GB"),
                        spec("Camera", "Rear", "12 MP + 10 MP + LiDAR"),
                        spec("Battery", "Life", "Up to 10 hours")));

        // Wearables
        saveProduct("Apple Watch Ultra 2", "apple-watch-ultra-2",
                "The most rugged and capable Apple Watch",
                "Apple Watch Ultra 2 with S9 SiP, precision dual-frequency GPS, Action button, 36-hour battery life, and 100m water resistance.",
                new BigDecimal("89900"), null, "APPLE-AWU2",
                55, wearables, apple, false,
                List.of(
                        spec("Display", "Screen Size", "49mm Always-On Retina"),
                        spec("Performance", "Processor", "S9 SiP"),
                        spec("Battery", "Life", "36 hours"),
                        spec("General", "Water Resistance", "100m / EN13319"),
                        spec("General", "Material", "Titanium Case")));

        // --- Coupons ---
        Coupon welcome = Coupon.builder()
                .code("WELCOME10")
                .description("10% off on your first order")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(BigDecimal.TEN)
                .minOrderAmount(new BigDecimal("999"))
                .maxDiscount(new BigDecimal("2000"))
                .validFrom(LocalDateTime.now())
                .validUntil(LocalDateTime.now().plusMonths(6))
                .isActive(true)
                .build();
        couponRepository.save(welcome);

        Coupon flat500 = Coupon.builder()
                .code("FLAT500")
                .description("Flat ₹500 off on orders above ₹4999")
                .discountType(Coupon.DiscountType.FIXED)
                .discountValue(new BigDecimal("500"))
                .minOrderAmount(new BigDecimal("4999"))
                .validFrom(LocalDateTime.now())
                .validUntil(LocalDateTime.now().plusMonths(3))
                .isActive(true)
                .build();
        couponRepository.save(flat500);

        Coupon mega20 = Coupon.builder()
                .code("MEGA20")
                .description("20% off on orders above ₹19999")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("20"))
                .minOrderAmount(new BigDecimal("19999"))
                .maxDiscount(new BigDecimal("10000"))
                .usageLimit(100)
                .validFrom(LocalDateTime.now())
                .validUntil(LocalDateTime.now().plusMonths(1))
                .isActive(true)
                .build();
        couponRepository.save(mega20);

        log.info("✅ Database seeded successfully!");
        log.info("   Admin: admin@electrozone.com / Admin@123");
        log.info("   Customer: john@example.com / User@123");
    }

    // --- Helper Methods ---

    private Brand saveBrand(String name, String slug, String description) {
        return brandRepository.save(Brand.builder().name(name).slug(slug).description(description).build());
    }

    private Category saveCategory(String name, String slug, String desc, String icon, int order, Category parent) {
        return categoryRepository.save(Category.builder()
                .name(name).slug(slug).description(desc).iconName(icon).sortOrder(order).parent(parent).build());
    }

    private Product saveProduct(String name, String slug, String shortDesc, String desc,
            BigDecimal price, BigDecimal salePrice, String sku,
            int stock, Category category, Brand brand, boolean featured,
            List<ProductSpec> specs) {
        Product product = Product.builder()
                .name(name).slug(slug).shortDescription(shortDesc).description(desc)
                .price(price).salePrice(salePrice).sku(sku)
                .stockQuantity(stock).category(category).brand(brand).isFeatured(featured)
                .build();

        for (ProductSpec spec : specs) {
            spec.setProduct(product);
            product.getSpecifications().add(spec);
        }

        return productRepository.save(product);
    }

    private ProductSpec spec(String group, String key, String value) {
        return ProductSpec.builder().specGroup(group).specKey(key).specValue(value).build();
    }
}
