package com.yukong.droneproductservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.droneproductservice.pojo.entity.ProductCategory;
import com.yukong.droneproductservice.pojo.vo.CategoryVO;
import com.yukong.droneproductservice.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryVO>>> getCategoryTree() {
        List<CategoryVO> categories = categoryService.getCategoryTree();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductCategory>> getCategoryById(@PathVariable Long id) {
        ProductCategory category = categoryService.getCategoryById(id);
        if (category != null) {
            return ResponseEntity.ok(ApiResponse.success(category));
        }
        return ResponseEntity.ok(ApiResponse.error("分类不存在"));
    }

    @GetMapping("/children/{parentId}")
    public ResponseEntity<ApiResponse<List<ProductCategory>>> getChildrenByParentId(@PathVariable Long parentId) {
        List<ProductCategory> categories = categoryService.getChildrenByParentId(parentId);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductCategory>> createCategory(@RequestBody ProductCategory category) {
        ProductCategory savedCategory = categoryService.saveCategory(category);
        return ResponseEntity.ok(ApiResponse.success(savedCategory));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductCategory>> updateCategory(@PathVariable Long id, @RequestBody ProductCategory category) {
        category.setId(id);
        boolean updated = categoryService.updateCategory(category);
        if (updated) {
            ProductCategory updatedCat = categoryService.getCategoryById(id);
            return ResponseEntity.ok(ApiResponse.success(updatedCat));
        }
        return ResponseEntity.ok(ApiResponse.error("更新分类失败"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCategory(@PathVariable Long id) {
        boolean deleted = categoryService.deleteCategory(id);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("删除分类失败"));
    }
}