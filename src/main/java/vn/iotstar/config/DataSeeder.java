package vn.iotstar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedGraphQLData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category laptop = categoryRepository.save(Category.builder()
                        .name("Laptop & Workstation").images("/images/laptop.jpg").status(1).build());
                Category phone = categoryRepository.save(Category.builder()
                        .name("Điện thoại Smartphone").images("/images/phone.jpg").status(1).build());
                Category tablet = categoryRepository.save(Category.builder()
                        .name("Máy tính bảng Tablet").images("/images/ipad.jpg").status(1).build());
                Category accessory = categoryRepository.save(Category.builder()
                        .name("Âm thanh & Đồng hồ").images("/images/audio.jpg").status(1).build());

                productRepository.save(Product.builder()
                        .title("Tai nghe Sony WH-1000XM5").quantity(35).price(7490000.0)
                        .description("Chống ồn chủ động ANC, pin 30 giờ").images("/images/audio.jpg").category(accessory).build());
                productRepository.save(Product.builder()
                        .title("Điện thoại Oppo A6").quantity(80).price(8000000.0)
                        .description("Màn hình AMOLED 120Hz, sạc nhanh 67W").images("/images/phone.jpg").category(phone).build());
                productRepository.save(Product.builder()
                        .title("Apple Watch Series 10 GPS").quantity(24).price(10490000.0)
                        .description("Theo dõi sức khỏe toàn diện, màn hình OLED rộng").images("/images/watch.jpg").category(accessory).build());
                productRepository.save(Product.builder()
                        .title("iPad Pro 11 inch M4").quantity(15).price(26990000.0)
                        .description("Chip Apple M4, màn hình Ultra Retina XDR").images("/images/ipad.jpg").category(tablet).build());
                productRepository.save(Product.builder()
                        .title("Laptop Gaming ASUS ROG Strix").quantity(12).price(28500000.0)
                        .description("Intel Core i7, RTX 4060, RAM 16GB, SSD 1TB").images("/images/laptop.jpg").category(laptop).build());
                productRepository.save(Product.builder()
                        .title("iPhone 16 Pro Max 256GB").quantity(20).price(33990000.0)
                        .description("Chip A18 Pro, khung Titan, camera 48MP").images("/images/phone.jpg").category(phone).build());
                productRepository.save(Product.builder()
                        .title("MacBook Pro 14 M3 Pro").quantity(10).price(49990000.0)
                        .description("Apple M3 Pro 18GB/512GB Liquid Retina XDR").images("/images/laptop.jpg").category(laptop).build());
            }
        };
    }
}
