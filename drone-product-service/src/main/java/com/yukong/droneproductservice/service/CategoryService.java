package com.yukong.droneproductservice.service;

import com.yukong.droneproductservice.pojo.entity.ProductCategory;
import com.yukong.droneproductservice.pojo.vo.CategoryVO;

import java.util.List;

public interface CategoryService {
    /**
     * 获取所有分类树形结构
     * @return 分类树
     */
    List<CategoryVO> getCategoryTree();
    
    /**
     * 根据父级ID获取子分类
     * @param parentId 父级ID
     * @return 子分类列表
     */
    List<ProductCategory> getChildrenByParentId(Long parentId);
    
    /**
     * 根据ID获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    ProductCategory getCategoryById(Long id);
    
    /**
     * 根据ID获取分类详情（继承自IService）
     * @param id 分类ID
     * @return 分类详情
     */
    ProductCategory getById(Long id);
    
    /**
     * 保存分类
     * @param category 分类信息
     * @return 保存后的分类
     */
    ProductCategory saveCategory(ProductCategory category);
    
    /**
     * 更新分类
     * @param category 分类信息
     * @return 是否更新成功
     */
    boolean updateCategory(ProductCategory category);
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 是否删除成功
     */
    boolean deleteCategory(Long id);
}