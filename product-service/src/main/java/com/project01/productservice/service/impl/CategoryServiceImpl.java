package com.project01.productservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.productservice.dto.request.CategoryRequest;
import com.project01.productservice.dto.response.CategoryResponse;
import com.project01.productservice.entity.Category;
import com.project01.productservice.exception.ErrorCode;
import com.project01.productservice.repository.CategoryRepository;
import com.project01.productservice.service.CategoryService;
import com.project01.productservice.utils.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Danh mục dạng cây lưu bằng parent_id. Bảng danh mục nhỏ (vài trăm dòng) nên đọc hết rồi dựng cây
 * trong bộ nhớ, đơn giản và nhanh hơn truy vấn đệ quy.
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> getTree(boolean activeOnly) {
        List<Category> categories = activeOnly
                ? categoryRepository.findAllByIsActiveTrueOrderBySortOrderAscIdAsc()
                : categoryRepository.findAllByOrderBySortOrderAscIdAsc();

        Map<Long, CategoryResponse> nodes = new LinkedHashMap<>();
        categories.forEach(category -> nodes.put(category.getId(), toResponse(category)));

        List<CategoryResponse> roots = new ArrayList<>();
        for (CategoryResponse node : nodes.values()) {
            if (node.getParentId() == null) {
                roots.add(node);
            } else if (nodes.containsKey(node.getParentId())) {
                nodes.get(node.getParentId()).getChildren().add(node);
            }
            // Cha bị tắt (không có trong nodes) -> cả nhánh con bị ẩn theo
        }
        return roots;
    }

    @Override
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (request.getParentId() != null) {
            getById(request.getParentId());
        }
        Category category = categoryRepository.save(Category.builder()
                .parentId(request.getParentId())
                .name(request.getName().trim())
                .slug(SlugUtil.toUniqueSlug(request.getName(), categoryRepository::existsBySlug))
                .imageUrl(request.getImageUrl())
                .sortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build());
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getById(id);
        validateParent(id, request.getParentId());

        if (!category.getName().equals(request.getName().trim())) {
            category.setSlug(SlugUtil.toUniqueSlug(request.getName(),
                    slug -> categoryRepository.existsBySlugAndIdNot(slug, id)));
        }
        category.setName(request.getName().trim());
        category.setParentId(request.getParentId());
        category.setImageUrl(request.getImageUrl());
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Category category = getById(id);
        category.setIsActive(false);
        categoryRepository.save(category);
    }

    @Override
    public Category getById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOTFOUND));
    }

    @Override
    public Set<Long> getSelfAndDescendantIds(Long categoryId) {
        Map<Long, List<Long>> childrenByParent = categoryRepository.findAll().stream()
                .filter(category -> category.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId,
                        Collectors.mapping(Category::getId, Collectors.toList())));
        Set<Long> result = new LinkedHashSet<>();
        Deque<Long> queue = new ArrayDeque<>(List.of(categoryId));
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (result.add(current)) {
                queue.addAll(childrenByParent.getOrDefault(current, List.of()));
            }
        }
        return result;
    }

    @Override
    public List<CategoryResponse> getPath(Long categoryId) {
        Map<Long, Category> byId = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        LinkedList<CategoryResponse> path = new LinkedList<>();
        Set<Long> visited = new HashSet<>();
        Category current = byId.get(categoryId);
        while (current != null && visited.add(current.getId())) {
            path.addFirst(toResponse(current));
            current = current.getParentId() == null ? null : byId.get(current.getParentId());
        }
        return path;
    }

    /** Cha không được là chính nó hoặc 1 danh mục con cháu của nó (sẽ tạo vòng lặp trong cây) */
    private void validateParent(Long id, Long parentId) {
        if (parentId == null) {
            return;
        }
        getById(parentId);
        if (getSelfAndDescendantIds(id).contains(parentId)) {
            throw new BusinessException(ErrorCode.CATEGORY_PARENT_INVALID);
        }
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .parentId(category.getParentId())
                .name(category.getName())
                .slug(category.getSlug())
                .imageUrl(category.getImageUrl())
                .sortOrder(category.getSortOrder())
                .isActive(category.getIsActive())
                .build();
    }
}
