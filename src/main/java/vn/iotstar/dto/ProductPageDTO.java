package vn.iotstar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import vn.iotstar.entity.Product;

import java.util.List;

@Data
@AllArgsConstructor
public class ProductPageDTO {
    private List<Product> content;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
