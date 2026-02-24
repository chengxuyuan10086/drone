package com.yukong.droneproductservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.droneproductservice.pojo.entity.DroneBrand;
import com.yukong.droneproductservice.service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/brands")
public class BrandController {
    
    @Autowired
    private BrandService brandService;
    
    @GetMapping
    public ResponseEntity<IPage<DroneBrand>> getBrandList(
            Integer page,
            Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 10 : size;
        
        Page<DroneBrand> pageParam = new Page<>(page, size);
        IPage<DroneBrand> brandPage = brandService.getBrandList(pageParam);
        return ResponseEntity.ok(brandPage);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DroneBrand> getBrandById(@PathVariable Long id) {
        DroneBrand brand = brandService.getBrandById(id);
        if (brand != null) {
            return ResponseEntity.ok(brand);
        }
        return ResponseEntity.notFound().build();
    }
}