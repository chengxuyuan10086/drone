package com.yukong.droneproductservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.droneproductservice.pojo.dto.ProductQueryParam;
import com.yukong.droneproductservice.pojo.entity.DroneSpu;
import com.yukong.droneproductservice.pojo.vo.ProductVO;

import java.util.List;

public interface ProductService extends com.baomidou.mybatisplus.extension.service.IService<com.yukong.droneproductservice.pojo.entity.DroneSpu> {
    DroneSpu getProductById(Long spuId);
    
    /**
     * 根据条件查询商品列表
     * @param queryParam 查询参数
     * @return 商品分页列表
     */
    IPage<ProductVO> getProductList(ProductQueryParam queryParam);
    
    /**
     * 根据ID获取商品详情
     * @param spuId SPU ID
     * @return 商品详情
     */
    ProductVO getProductDetail(Long spuId);
    
    /**
     * 获取热门商品列表
     * @param size 商品数量
     * @return 热门商品列表
     */
    List<ProductVO> getHotProducts(int size);
    
    /**
     * 获取推荐商品列表
     * @param size 商品数量
     * @return 推荐商品列表
     */
    List<ProductVO> getRecommendedProducts(int size);
    
    /**
     * 根据分类ID获取商品列表
     * @param categoryId 分类ID
     * @param page 分页参数
     * @return 商品分页列表
     */
    IPage<ProductVO> getProductsByCategory(Long categoryId, Page<DroneSpu> page);
    
    /**
     * 搜索商品
     * @param keyword 搜索关键词
     * @param page 分页参数
     * @return 商品分页列表
     */
    IPage<ProductVO> searchProducts(String keyword, Page<DroneSpu> page);
}