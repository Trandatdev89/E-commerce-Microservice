package com.project01.productservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttributeValueResponse {
    private Long id;
    private Long attributeId;
    private String value;
    private Integer sortOrder;
    private Boolean isActive;
}
