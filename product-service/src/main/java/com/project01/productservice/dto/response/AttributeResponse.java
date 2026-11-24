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
public class AttributeResponse {
    private Long id;
    private String code;
    private String name;
    private Integer sortOrder;
    private Boolean isActive;
    @Builder.Default
    private List<AttributeValueResponse> values = new ArrayList<>();
}
