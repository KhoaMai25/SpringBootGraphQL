package vn.iotstar.dto;

import lombok.Data;

@Data
public class CategoryInput {
    private String name;
    private String images;
    private Integer status = 1;
}
