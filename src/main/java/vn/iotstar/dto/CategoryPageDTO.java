package vn.iotstar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import vn.iotstar.entity.Category;

import java.util.List;

@Data
@AllArgsConstructor
public class CategoryPageDTO {
    private List<Category> content;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
