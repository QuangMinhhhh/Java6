package com.phonestore.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.phonestore.entity.Phone;
import com.phonestore.entity.User;
import com.phonestore.repository.PhoneRepository;
import com.phonestore.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PhoneRepository phoneRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedPhones();
        seedUsers();
    }

    private String createImageUrlsJson(String... urls) {
        // Manually build JSON array to avoid JSON parsing issues
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < urls.length; i++) {
            json.append("\"").append(urls[i]).append("\"");
            if (i < urls.length - 1) {
                json.append(",");
            }
        }
        json.append("]");
        return json.toString();
    }

    @SuppressWarnings("unchecked")
    private void seedPhones() {
        if (phoneRepository.count() > 0) {
            return;
        }

        phoneRepository.saveAll(Arrays.asList(
            // IPHONE - 4 products
            new Phone(null, "iPhone 15 Pro Max", "Điện thoại cao cấp với màn hình 6.7 inch, camera 48MP, chip A17 Pro", new BigDecimal("1199.99"), 50, "Apple", "iPhone 15 Pro Max", "Titanium Black", "256GB", "8GB", "https://cdn2.fptshop.com.vn/unsafe/828x0/filters:format(webp):quality(75)/2024_4_16_638488768368578332_2.jpg", createImageUrlsJson("https://cdn2.fptshop.com.vn/unsafe/828x0/filters:format(webp):quality(75)/2024_4_16_638488768368578332_2.jpg", "https://bachlongstore.vn/vnt_upload/product/405194859_702819385171093_7384588696185160667_n.png", "https://cdn.tgdd.vn/Files/2023/10/04/1550432/10-051023-194852-800-resize.jpg"), true, new BigDecimal("5")),
            
            new Phone(null, "iPhone 15 Pro", "Điện thoại cao cấp với màn hình 6.1 inch, camera 48MP, chip A17 Pro", new BigDecimal("999.99"), 45, "Apple", "iPhone 15 Pro", "Silver", "256GB", "8GB", "https://encrypted-tbn3.gstatic.com/shopping?q=tbn:ANd9GcT5o5NFFr-5FyHgflanNkLNJ_MjSj3FyNLin88lCyPcaYm0q4M_HbpiPCvFyP2HolGQjcbv7RiQmiOdjuTHbsiO_RFcLs_aDbZcicTCkPq-0R6bj4PJ0GeMF9EcJ3v6bmxTMCYKFKE&usqp=CAc", createImageUrlsJson("https://encrypted-tbn3.gstatic.com/shopping?q=tbn:ANd9GcT5o5NFFr-5FyHgflanNkLNJ_MjSj3FyNLin88lCyPcaYm0q4M_HbpiPCvFyP2HolGQjcbv7RiQmiOdjuTHbsiO_RFcLs_aDbZcicTCkPq-0R6bj4PJ0GeMF9EcJ3v6bmxTMCYKFKE&usqp=CAc", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQomw9pQ8JLm2xM12SRcctKZIdT4_KwQXmEWg&s", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRD2kivL51JoAs3ZNpi1CuxMpVabg0sFiGADQ&s"), true, new BigDecimal("5")),
            
            new Phone(null, "iPhone 15", "Điện thoại tầm trung với màn hình 6.1 inch, chip A16 Bionic", new BigDecimal("799.99"), 40, "Apple", "iPhone 15", "Blue", "128GB", "6GB", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1505228395891-9a51e7e86e81?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1519389950473-47ba0277781c?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            new Phone(null, "iPhone 14", "Điện thoại với chip A15 Bionic, camera Night Mode", new BigDecimal("699.99"), 50, "Apple", "iPhone 14", "Black", "128GB", "6GB", "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1512941691920-25bde2e6b217?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1511707116822-f5c98e4917ff?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            // SAMSUNG - 3 products
            new Phone(null, "Samsung Galaxy S24 Ultra", "Điện thoại flagship với màn hình AMOLED 120Hz, camera 200MP", new BigDecimal("1299.99"), 45, "Samsung", "Galaxy S24 Ultra", "Onyx Black", "256GB", "12GB", "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1523707267537-b85faf00c69b?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1477528907808-91f386feda73?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("6")),
            
            new Phone(null, "Samsung Galaxy S24+", "Điện thoại cao cấp với chip Snapdragon 8 Gen 3, camera 50MP", new BigDecimal("999.99"), 50, "Samsung", "Galaxy S24+", "Marble Gray", "256GB", "12GB", "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1502920917128-1aa500764cbd?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1516321318423-f06f70674e90?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1505228395891-9a51e7e86e81?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            new Phone(null, "Samsung Galaxy S24", "Điện thoại tầm trung với chip Snapdragon 8 Gen 3, camera 50MP", new BigDecimal("799.99"), 48, "Samsung", "Galaxy S24", "Phantom White", "256GB", "8GB", "https://images.unsplash.com/photo-1514306688989-7e0d0c8b0d0b?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1514306688989-7e0d0c8b0d0b?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1483389127117-b6a2102724ae?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            // OPPO - 2 products
            new Phone(null, "Oppo Find X7 Ultra", "Điện thoại camera periscope 3x 50MP, chip Snapdragon 8 Gen 3", new BigDecimal("849.99"), 35, "Oppo", "Find X7 Ultra", "Black", "512GB", "16GB", "https://images.unsplash.com/photo-1611532736579-6b16e2b50449?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1611532736579-6b16e2b50449?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1522304552912-652862c954ec?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            new Phone(null, "Oppo Reno 11 Pro", "Điện thoại chuyên selfie với camera 32MP, chip MediaTek Dimensity", new BigDecimal("649.99"), 40, "Oppo", "Reno 11 Pro", "Purple", "256GB", "12GB", "https://images.unsplash.com/photo-1515707116822-f5c98e4917ff?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1515707116822-f5c98e4917ff?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1523707267537-b85faf00c69b?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            // XIAOMI - 2 products
            new Phone(null, "Xiaomi 14 Ultra", "Điện thoại máy ảnh với optics Leica, Snapdragon 8 Gen 3 Leading", new BigDecimal("799.99"), 60, "Xiaomi", "14 Ultra", "Space Black", "512GB", "16GB", "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1522304552912-652862c954ec?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            new Phone(null, "Xiaomi 14", "Điện thoại với chip Snapdragon 8 Gen 3, màn hình AMOLED 144Hz", new BigDecimal("599.99"), 55, "Xiaomi", "14", "White", "256GB", "12GB", "https://images.unsplash.com/photo-1510557904b6f4db8a77e77e9a63fc8e4e27e3891?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1510557904b6f4db8a77e77e9a63fc8e4e27e3891?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1511235541326-bfc3a52f4e5b?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1505228395891-9a51e7e86e81?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0")),
            
            // VIVO - 1 product
            new Phone(null, "Vivo X100 Pro", "Điện thoại chụp ảnh chuyên nghiệp với Zeiss lens, MediaTek Dimensity 9300", new BigDecimal("799.99"), 50, "Vivo", "X100 Pro", "Black", "512GB", "16GB", "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?auto=format&fit=crop&w=900&q=80", createImageUrlsJson("https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1523350335684-37898b6baf30?auto=format&fit=crop&w=900&q=80"), true, new BigDecimal("0"))
        ));
    }

    private void seedUsers() {
        // Tạo tài khoản admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@tqmstore.local");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Quản trị viên");
            admin.setRole("ADMIN");
            admin.setActive(true);
            admin.setCreatedDate(LocalDateTime.now());
            admin.setUpdatedDate(LocalDateTime.now());
            userRepository.save(admin);
        }

        // Tạo tài khoản minh với mật khẩu 1
        if (!userRepository.existsByUsername("minh")) {
            User minh = new User();
            minh.setUsername("minh");
            minh.setEmail("minh@tqmstore.local");
            minh.setPassword(passwordEncoder.encode("1"));
            minh.setFullName("Nguyễn Văn Minh");
            minh.setRole("USER");
            minh.setActive(true);
            minh.setCreatedDate(LocalDateTime.now());
            minh.setUpdatedDate(LocalDateTime.now());
            userRepository.save(minh);
        }
    }
}
