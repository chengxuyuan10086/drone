package com.yukong.droneproductservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.dto.ProductDTO;
import com.yukong.droneproductservice.pojo.dto.ProductQueryParam;
import com.yukong.droneproductservice.pojo.entity.DroneSpu;
import com.yukong.droneproductservice.pojo.vo.ProductVO;
import com.yukong.droneproductservice.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/{spuId}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProduct(@PathVariable Long spuId) {
        System.out.println("收到商品查询请求，商品ID: " + spuId);
        ProductVO productVO = productService.getProductDetail(spuId);
        System.out.println("商品服务查询结果: " + productVO);
        if (productVO != null) {
            ProductDTO productDTO = convertToProductDTO(productVO);
            System.out.println("转换后的ProductDTO: " + productDTO);
            System.out.println("ProductDTO各字段值 - ID: " + productDTO.getId() + ", Name: " + productDTO.getName() + ", Price: " + productDTO.getPrice() + ", Pictures: " + productDTO.getPictures());
            return ResponseEntity.ok(ApiResponse.success(productDTO));
        }
        System.out.println("商品不存在，ID: " + spuId);
        return ResponseEntity.ok(ApiResponse.error("商品不存在"));
    }
    
    // 添加内部服务调用接口，直接返回ProductDTO，不包装在ApiResponse中
    @GetMapping("/internal/{spuId}")
    public ProductDTO getInternalProduct(@PathVariable Long spuId) {
        System.out.println("收到内部服务调用请求，商品ID: " + spuId);
        ProductVO productVO = productService.getProductDetail(spuId);
        System.out.println("内部服务调用 - 商品服务查询结果: " + productVO);
        if (productVO != null) {
            ProductDTO productDTO = convertToProductDTO(productVO);
            System.out.println("内部服务调用 - 转换后的ProductDTO: " + productDTO);
            return productDTO;
        }
        System.out.println("内部服务调用 - 商品不存在，ID: " + spuId);
        return null;
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<IPage<ProductDTO>>> getProductList(ProductQueryParam queryParam) {
        IPage<ProductVO> productVOPage = productService.getProductList(queryParam);
        IPage<ProductDTO> productDTOPage = convertToProductDTOPage(productVOPage);
        return ResponseEntity.ok(ApiResponse.success(productDTOPage));
    }
    
    /**
     * 获取热门商品列表
     */
    @GetMapping("/hot")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getHotProducts(@RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        List<ProductVO> productVOList = productService.getHotProducts(size != null ? size : 10);
        List<ProductDTO> productDTOList = productVOList.stream()
            .map(this::convertToProductDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(productDTOList));
    }
    
    /**
     * 获取推荐商品列表
     */
    @GetMapping("/recommended")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getRecommendedProducts(@RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        List<ProductVO> productVOList = productService.getRecommendedProducts(size != null ? size : 10);
        List<ProductDTO> productDTOList = productVOList.stream()
            .map(this::convertToProductDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(productDTOList));
    }
    
    /**
     * 根据分类ID获取商品列表
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<IPage<ProductDTO>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        
        Page<DroneSpu> pageObj = new Page<>(page != null ? page : 1, size != null ? size : 10);
        IPage<ProductVO> productVOPage = productService.getProductsByCategory(categoryId, pageObj);
        IPage<ProductDTO> productDTOPage = convertToProductDTOPage(productVOPage);
        return ResponseEntity.ok(ApiResponse.success(productDTOPage));
    }
    
    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<IPage<ProductDTO>>> searchProducts(
            @RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        
        Page<DroneSpu> pageObj = new Page<>(page != null ? page : 1, size != null ? size : 10);
        IPage<ProductVO> productVOPage = productService.searchProducts(keyword != null ? keyword : "", pageObj);
        IPage<ProductDTO> productDTOPage = convertToProductDTOPage(productVOPage);
        return ResponseEntity.ok(ApiResponse.success(productDTOPage));
    }
    
    /**
     * 将ProductVO转换为ProductDTO
     * @param productVO 商品VO对象
     * @return ProductDTO对象
     */
    private ProductDTO convertToProductDTO(ProductVO productVO) {
        ProductDTO productDTO = new ProductDTO();
        // 复制公共字段
        productDTO.setId(productVO.getId());
        productDTO.setName(productVO.getName());
        productDTO.setTitle(productVO.getTitle());
        productDTO.setDescription(productVO.getDescription());
        productDTO.setPrice(productVO.getListPrice()); // 使用listPrice作为price
        productDTO.setStock(productVO.getStock());
        productDTO.setPictures(productVO.getPictures());
        productDTO.setCategoryId(productVO.getCategoryId());
        productDTO.setCategoryName(productVO.getCategoryName());
        productDTO.setCreateTime(productVO.getCreateTime());
        productDTO.setUpdateTime(productVO.getUpdateTime());
        return productDTO;
    }
    
    /**
     * 将ProductVO的分页结果转换为ProductDTO的分页结果
     * @param productVOPage ProductVO分页对象
     * @return ProductDTO分页对象
     */
    private IPage<ProductDTO> convertToProductDTOPage(IPage<ProductVO> productVOPage) {
        Page<ProductDTO> productDTOPage = new Page<>();
        productDTOPage.setCurrent(productVOPage.getCurrent());
        productDTOPage.setSize(productVOPage.getSize());
        productDTOPage.setTotal(productVOPage.getTotal());
        productDTOPage.setPages(productVOPage.getPages());
        
        List<ProductDTO> productDTOList = productVOPage.getRecords().stream()
            .map(this::convertToProductDTO)
            .collect(Collectors.toList());
        productDTOPage.setRecords(productDTOList);
        
        return productDTOPage;
    }
}