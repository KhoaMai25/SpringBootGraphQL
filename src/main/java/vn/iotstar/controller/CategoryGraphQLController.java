package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPageDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class CategoryGraphQLController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @QueryMapping
    public List<Category> categories() {
        return categoryRepository.findAll(Sort.by("id").ascending());
    }

    @QueryMapping
    public Optional<Category> categoryById(@Argument Long id) {
        return categoryRepository.findById(id);
    }

    @QueryMapping
    public CategoryPageDTO categoriesPaginated(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size
    ) {
        int safePage = page != null && page >= 0 ? page : 0;
        int safeSize = size != null && size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());
        Page<Category> result = StringUtils.hasText(keyword)
                ? categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable)
                : categoryRepository.findAll(pageable);
        return new CategoryPageDTO(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> productsOfCategory(Category category) {
        return productRepository.findByCategoryIdOrderByPriceAsc(category.getId());
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category cate = Category.builder()
                .name(input.getName().trim())
                .images(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : "/images/laptop.jpg")
                .status(input.getStatus() != null ? input.getStatus() : 1)
                .build();
        return categoryRepository.save(cate);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category cate = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + id));
        cate.setName(input.getName().trim());
        if (input.getImages() != null) {
            cate.setImages(input.getImages().trim());
        }
        if (input.getStatus() != null) {
            cate.setStatus(input.getStatus());
        }
        return categoryRepository.save(cate);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
