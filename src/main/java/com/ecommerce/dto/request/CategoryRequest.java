package com.ecommerce.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoryRequest {
    private String name;
    private String slug;
    private Long parentId;
    private String description;
    private String imageUrl;
    private boolean active;
}