package com.yukong.droneproductservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yukong.droneproductservice.pojo.dto.ProductQueryParam;
import com.yukong.droneproductservice.pojo.vo.ProductVO;
import com.yukong.droneproductservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
public class SearchController {
    
    @Autowired
    private ProductService productService;
    
    @GetMapping("/products")
    public ResponseEntity<IPage<ProductVO>> searchProducts(ProductQueryParam queryParam) {
        // 设置默认排序为相关性排序
        if (queryParam.getSortBy() == null) {
            queryParam.setSortBy("relevance");
        }
        
        IPage<ProductVO> productList = productService.getProductList(queryParam);
        return ResponseEntity.ok(productList);
    }
}