package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPageDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ProductGraphQLController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Mục 5.1: Hiển thị tất cả product có price từ thấp đến cao hiển thị trong trang home.
     */
    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    /**
     * Mục 5.2: Lấy tất cả product của 01 category hiển thị trong trang home.
     */
    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryIdOrderByPriceAsc(categoryId);
    }

    @QueryMapping
    public List<Product> products() {
        return productRepository.findAll(Sort.by("id").descending());
    }

    @QueryMapping
    public Optional<Product> productById(@Argument Long id) {
        return productRepository.findById(id);
    }

    /**
     * Mục 5.3: Tìm kiếm có phân trang trên bảng Product.
     */
    @QueryMapping
    public ProductPageDTO productsPaginated(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument Integer page,
            @Argument Integer size
    ) {
        int safePage = page != null && page >= 0 ? page : 0;
        int safeSize = size != null && size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("price").ascending());

        Page<Product> result;
        boolean hasKw = StringUtils.hasText(keyword);
        if (categoryId != null && hasKw) {
            result = productRepository.findByCategoryIdAndTitleContainingIgnoreCase(categoryId, keyword.trim(), pageable);
        } else if (categoryId != null) {
            result = productRepository.findByCategoryId(categoryId, pageable);
        } else if (hasKw) {
            result = productRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            result = productRepository.findAll(pageable);
        }

        return new ProductPageDTO(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category cate = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + input.getCategoryId()));
        Product prod = Product.builder()
                .title(input.getTitle().trim())
                .quantity(input.getQuantity() != null ? input.getQuantity() : 0)
                .price(input.getPrice() != null ? input.getPrice() : 0.0)
                .description(input.getDescription() != null ? input.getDescription().trim() : "")
                .images(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : "/images/laptop.jpg")
                .category(cate)
                .build();
        return productRepository.save(prod);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product prod = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product #" + id));
        Category cate = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + input.getCategoryId()));

        prod.setTitle(input.getTitle().trim());
        prod.setQuantity(input.getQuantity() != null ? input.getQuantity() : prod.getQuantity());
        prod.setPrice(input.getPrice() != null ? input.getPrice() : prod.getPrice());
        prod.setDescription(input.getDescription() != null ? input.getDescription().trim() : prod.getDescription());
        if (StringUtils.hasText(input.getImages())) {
            prod.setImages(input.getImages().trim());
        }
        prod.setCategory(cate);
        return productRepository.save(prod);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }
}
