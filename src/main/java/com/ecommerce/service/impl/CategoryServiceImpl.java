package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.entity.Category;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;


    // =====================================================
    // GET ALL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository
                .findByParentIsNull()
                .stream()
                .map(ProductMapper::toCategoryResponse)
                .collect(Collectors.toList());
    }


    // =====================================================
    // GET BY SLUG
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {

        Category category =
                categoryRepository
                        .findBySlug(slug)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Category not found: " + slug
                                        )
                        );

        return ProductMapper.toCategoryResponse(category);
    }


    // =====================================================
    // CREATE
    // =====================================================

    @Override
    @Transactional
    public CategoryResponse createCategory(
            CategoryRequest request
    ) {

        if (
                categoryRepository.existsBySlug(
                        request.getSlug()
                )
        ) {
            throw new IllegalArgumentException(
                    "Category slug already exists: "
                            + request.getSlug()
            );
        }


        Category parent = null;

        if (
                request.getParentId() != null
        ) {

            parent =
                    categoryRepository
                            .findById(
                                    request.getParentId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Parent category not found"
                                            )
                            );
        }


        Category category =
                Category.builder()
                        .name(
                                request.getName()
                        )
                        .slug(
                                request.getSlug()
                        )
                        .parent(
                                parent
                        )
                        .description(
                                request.getDescription()
                        )
                        .imageUrl(
                                request.getImageUrl()
                        )
                        .active(
                                request.isActive()
                        )
                        .build();


        Category savedCategory =
                categoryRepository.save(
                        category
                );


        return ProductMapper.toCategoryResponse(
                savedCategory
        );
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request
    ) {

        Category category =
                categoryRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Category not found"
                                        )
                        );


        // -----------------------------------------
        // SLUG
        // -----------------------------------------

        if (
                request.getSlug() != null &&
                        !request.getSlug()
                                .equals(category.getSlug())
        ) {

            if (
                    categoryRepository.existsBySlug(
                            request.getSlug()
                    )
            ) {
                throw new IllegalArgumentException(
                        "Category slug already exists: "
                                + request.getSlug()
                );
            }

            category.setSlug(
                    request.getSlug()
            );
        }


        // -----------------------------------------
        // BASIC DETAILS
        // -----------------------------------------

        category.setName(
                request.getName()
        );

        category.setDescription(
                request.getDescription()
        );

        category.setImageUrl(
                request.getImageUrl()
        );

        category.setActive(
                request.isActive()
        );


        // -----------------------------------------
        // PARENT
        // -----------------------------------------

        if (
                request.getParentId() == null
        ) {

            category.setParent(null);

        } else {

            if (
                    request.getParentId()
                            .equals(id)
            ) {
                throw new IllegalArgumentException(
                        "Category cannot be its own parent"
                );
            }


            Category parent =
                    categoryRepository
                            .findById(
                                    request.getParentId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Parent category not found"
                                            )
                            );


            category.setParent(
                    parent
            );
        }


        Category savedCategory =
                categoryRepository.save(
                        category
                );


        return ProductMapper.toCategoryResponse(
                savedCategory
        );
    }


    // =====================================================
    // DELETE / DEACTIVATE
    // =====================================================

    @Override
    @Transactional
    public void deleteCategory(
            Long id
    ) {

        Category category =
                categoryRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Category not found"
                                        )
                        );


        // Soft delete
        category.setActive(false);

        categoryRepository.save(
                category
        );
    }
}