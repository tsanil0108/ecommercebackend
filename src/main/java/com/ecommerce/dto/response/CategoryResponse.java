package com.ecommerce.dto.response;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private Long parentId;
    private String description;
    private String imageUrl;
    private boolean active;
    private List<CategoryResponse> children;
}