package com.yukong.droneproductservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.droneproductservice.mapper.ProductCategoryMapper;
import com.yukong.droneproductservice.pojo.entity.ProductCategory;
import com.yukong.droneproductservice.pojo.vo.CategoryVO;
import com.yukong.droneproductservice.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements CategoryService {
    
    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    
    @Override
    public List<CategoryVO> getCategoryTree() {
        // 查询所有启用的分类
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("enable", 1);
        List<ProductCategory> allCategories = productCategoryMapper.selectList(queryWrapper);
        
        // 构建树形结构
        return buildCategoryTree(allCategories, 0L);
    }
    
    @Override
    public List<ProductCategory> getChildrenByParentId(Long parentId) {
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", parentId).eq("enable", 1);
        return productCategoryMapper.selectList(queryWrapper);
    }
    
    @Override
    public ProductCategory getCategoryById(Long id) {
        return productCategoryMapper.selectById(id);
    }
    
    /**
     * 构建分类树形结构
     * @param categories 所有分类
     * @param parentId 父级ID
     * @return 树形结构
     */
    private List<CategoryVO> buildCategoryTree(List<ProductCategory> categories, Long parentId) {
        // 筛选出当前层级的分类
        List<ProductCategory> currentLevel = categories.stream()
                .filter(category -> parentId.equals(category.getParentId()))
                .collect(Collectors.toList());
        
        // 转换为VO并递归构建子树
        List<CategoryVO> result = new ArrayList<>();
        for (ProductCategory category : currentLevel) {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(category, vo);
            
            // 递归获取子分类
            List<CategoryVO> children = buildCategoryTree(categories, category.getId());
            vo.setChildren(children);
            
            result.add(vo);
        }
        
        return result;
    }
    
    @Override
    public ProductCategory getById(Long id) {
        return productCategoryMapper.selectById(id);
    }
    
    @Override
    public ProductCategory saveCategory(ProductCategory category) {
        int result = productCategoryMapper.insert(category);
        if (result > 0) {
            return productCategoryMapper.selectById(category.getId());
        }
        return null;
    }
    
    @Override
    public boolean updateCategory(ProductCategory category) {
        return productCategoryMapper.updateById(category) > 0;
    }
    
    @Override
    public boolean deleteCategory(Long id) {
        return productCategoryMapper.deleteById(id) > 0;
    }
}