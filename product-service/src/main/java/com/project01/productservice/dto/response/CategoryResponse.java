package com.project01.productservice.dto.response;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryResponse {
    private Long id;
    private Long parentId;
    private String name;
    private String slug;
    private String imageUrl;
    private Integer sortOrder;
    private Boolean isActive;
    /** Danh mục con (chỉ có trong API dạng cây) */
    @Builder.Default
    private List<CategoryResponse> children = new ArrayList<>();
}
