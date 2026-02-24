package com.yukong.droneproductservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.droneproductservice.mapper.*;
import com.yukong.droneproductservice.pojo.dto.ProductQueryParam;
import com.yukong.droneproductservice.pojo.entity.*;
import com.yukong.droneproductservice.pojo.vo.ProductVO;
import com.yukong.droneproductservice.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<DroneSpuMapper, DroneSpu> implements ProductService {

    @Autowired
    private DroneSpuMapper droneSpuMapper;
    
    @Autowired
    private DroneSkuMapper droneSkuMapper;
    
    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    
    @Autowired
    private DroneBrandMapper droneBrandMapper;
    
    @Autowired
    private DroneAttributeMapper droneAttributeMapper;
    
    @Autowired
    private DroneAttributeTemplateMapper droneAttributeTemplateMapper;

    @Override
    public DroneSpu getProductById(Long spuId) {
        return droneSpuMapper.selectById(spuId);
    }
    
    @Override
    public IPage<ProductVO> getProductList(ProductQueryParam queryParam) {
        // 创建分页对象
        Page<DroneSpu> page = new Page<>(queryParam.getPage(), queryParam.getSize());
        
        // 构建查询条件
        QueryWrapper<DroneSpu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0).eq("is_published", 1);
        
        // 关键词搜索
        if (StringUtils.hasText(queryParam.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                    .like("name", queryParam.getKeyword())
                    .or()
                    .like("title", queryParam.getKeyword())
                    .or()
                    .like("description", queryParam.getKeyword())
                    .or()
                    .like("keywords", queryParam.getKeyword()));
        }
        
        // 分类筛选
        if (queryParam.getCategoryId() != null) {
            queryWrapper.eq("category_id", queryParam.getCategoryId());
        }
        
        // 品牌筛选
        if (queryParam.getBrandId() != null) {
            queryWrapper.eq("brand_id", queryParam.getBrandId());
        }
        
        // 排序
        if ("sales".equals(queryParam.getSortBy())) {
            queryWrapper.orderByDesc("sales");
        } else if ("price".equals(queryParam.getSortBy())) {
            queryWrapper.orderByDesc("list_price");
        } else if ("createTime".equals(queryParam.getSortBy())) {
            queryWrapper.orderByDesc("create_time");
        } else {
            queryWrapper.orderByDesc("sort");
        }
        
        // 执行分页查询
        IPage<DroneSpu> spuPage = droneSpuMapper.selectPage(page, queryWrapper);
        
        // 转换为VO对象
        Page<ProductVO> voPage = new Page<>(spuPage.getCurrent(), spuPage.getSize(), spuPage.getTotal());
        voPage.setRecords(spuPage.getRecords().stream().map(this::convertToProductVO).toList());
        
        return voPage;
    }
    
    @Override
    public ProductVO getProductDetail(Long spuId) {
        // 查询SPU信息
        DroneSpu spu = droneSpuMapper.selectById(spuId);
        if (spu == null || spu.getIsDeleted() == 1 || spu.getIsPublished() == 0) {
            return null;
        }
        
        return convertToProductVO(spu);
    }
    
    @Override
    public List<ProductVO> getHotProducts(int size) {
        QueryWrapper<DroneSpu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                .eq("is_published", 1)
                .orderByDesc("sales")
                .last("LIMIT " + size);
        
        List<DroneSpu> spuList = droneSpuMapper.selectList(queryWrapper);
        return spuList.stream().map(this::convertToProductVO).toList();
    }
    
    @Override
    public List<ProductVO> getRecommendedProducts(int size) {
        QueryWrapper<DroneSpu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                .eq("is_published", 1)
                .eq("is_recommend", 1)
                .orderByDesc("sort")
                .last("LIMIT " + size);
        
        List<DroneSpu> spuList = droneSpuMapper.selectList(queryWrapper);
        return spuList.stream().map(this::convertToProductVO).toList();
    }
    
    @Override
    public IPage<ProductVO> getProductsByCategory(Long categoryId, Page<DroneSpu> page) {
        // 获取所有子分类ID，包括当前分类ID
        List<Long> categoryIds = new ArrayList<>();
        getCategoryIds(categoryId, categoryIds);
        
        QueryWrapper<DroneSpu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                .eq("is_published", 1)
                .in("category_id", categoryIds) // 使用in查询，包含所有子分类ID
                .orderByDesc("sort");
        
        IPage<DroneSpu> spuPage = droneSpuMapper.selectPage(page, queryWrapper);
        
        Page<ProductVO> voPage = new Page<>(spuPage.getCurrent(), spuPage.getSize(), spuPage.getTotal());
        voPage.setRecords(spuPage.getRecords().stream().map(this::convertToProductVO).toList());
        
        return voPage;
    }
    
    /**
     * 递归获取所有子分类ID
     * @param categoryId 当前分类ID
     * @param categoryIds 存储所有分类ID的列表
     */
    private void getCategoryIds(Long categoryId, List<Long> categoryIds) {
        // 添加当前分类ID
        categoryIds.add(categoryId);
        
        // 查询当前分类的直接子分类
        List<ProductCategory> children = productCategoryMapper.selectList(
            new QueryWrapper<ProductCategory>().eq("parent_id", categoryId).eq("enable", 1)
        );
        
        // 递归获取子分类的子分类
        for (ProductCategory child : children) {
            getCategoryIds(child.getId(), categoryIds);
        }
    }
    
    @Override
    public IPage<ProductVO> searchProducts(String keyword, Page<DroneSpu> page) {
        QueryWrapper<DroneSpu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                .eq("is_published", 1)
                .and(wrapper -> wrapper
                        .like("name", keyword)
                        .or()
                        .like("title", keyword)
                        .or()
                        .like("description", keyword)
                        .or()
                        .like("keywords", keyword))
                .orderByDesc("sort");
        
        IPage<DroneSpu> spuPage = droneSpuMapper.selectPage(page, queryWrapper);
        
        Page<ProductVO> voPage = new Page<>(spuPage.getCurrent(), spuPage.getSize(), spuPage.getTotal());
        voPage.setRecords(spuPage.getRecords().stream().map(this::convertToProductVO).toList());
        
        return voPage;
    }
    
    /**
     * 将DroneSpu转换为ProductVO
     * @param spu SPU实体
     * @return ProductVO对象
     */
    private ProductVO convertToProductVO(DroneSpu spu) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(spu, vo);
        
        // 查询品牌详情并设置品牌描述和官网
        if (spu.getBrandId() != null) {
            DroneBrand brand = droneBrandMapper.selectById(spu.getBrandId());
            if (brand != null) {
                vo.setBrandDescription(brand.getDescription());
                vo.setBrandWebsite(brand.getWebsite());
            }
        }
        
        // 查询SKU列表，增加异常处理
        List<DroneSku> skuList = null;
        if (spu.getId() != null) {
            try {
                QueryWrapper<DroneSku> skuQueryWrapper = new QueryWrapper<>();
                skuQueryWrapper.eq("spu_id", spu.getId()).orderByAsc("sort");
                skuList = droneSkuMapper.selectList(skuQueryWrapper);
            } catch (Exception e) {
                // 记录错误但不抛出，避免影响整体功能
                System.err.println("查询SKU列表失败: " + e.getMessage());
                e.printStackTrace();
                skuList = List.of(); // 返回空列表而不是null
            }
        } else {
            skuList = List.of(); // 如果spuId为null，返回空列表
        }
        vo.setSkuList(skuList);
        
        return vo;
    }
}