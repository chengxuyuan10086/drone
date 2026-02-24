package com.yukong.dronefavoriteservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronefavoriteservice.client.ProductFeignClient;
import com.yukong.dronefavoriteservice.mapper.DroneFavoriteMapper;
import com.yukong.dronefavoriteservice.pojo.entity.DroneFavorite;
import com.yukong.dronefavoriteservice.pojo.vo.FavoriteVO;
import com.yukong.dronefavoriteservice.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class FavoriteServiceImpl extends ServiceImpl<DroneFavoriteMapper, DroneFavorite> implements FavoriteService {
    
    @Autowired
    private DroneFavoriteMapper droneFavoriteMapper;
    
    @Autowired
    private ProductFeignClient productFeignClient;
    
    @Override
    public boolean addFavorite(Long userId, Long spuId) {
        // 检查是否已收藏
        if (isFavorite(userId, spuId)) {
            return true; // 已收藏，直接返回成功
        }
        
        // 添加收藏
        DroneFavorite favorite = new DroneFavorite();
        favorite.setUserId(userId);
        favorite.setSpuId(spuId);
        favorite.setCreateTime(new Date());
        favorite.setUpdateTime(new Date());
        int result = droneFavoriteMapper.insert(favorite);
        return result > 0;
    }
    
    @Override
    public boolean removeFavorite(Long userId, Long spuId) {
        QueryWrapper<DroneFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("spu_id", spuId);
        int result = droneFavoriteMapper.delete(queryWrapper);
        return result > 0;
    }
    
    @Override
    public boolean isFavorite(Long userId, Long spuId) {
        QueryWrapper<DroneFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("spu_id", spuId);
        return droneFavoriteMapper.selectCount(queryWrapper) > 0;
    }
    
    @Override
    public IPage<FavoriteVO> getFavoritesByUser(Long userId, Integer page, Integer size) {
        // 创建分页对象
        Page<DroneFavorite> favoritePage = new Page<>(page, size);
        QueryWrapper<DroneFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        
        // 查询收藏记录
        IPage<DroneFavorite> favorites = droneFavoriteMapper.selectPage(favoritePage, queryWrapper);
        
        // 创建结果页，使用新的Page对象
        Page<FavoriteVO> resultPage = new Page<>();
        resultPage.setCurrent(favorites.getCurrent());
        resultPage.setSize(favorites.getSize());
        resultPage.setTotal(favorites.getTotal());
        resultPage.setPages(favorites.getPages());
        
        // 创建新的可变列表
        List<FavoriteVO> records = new ArrayList<>();
        
        // 转换为VO并获取商品信息
        for (DroneFavorite favorite : favorites.getRecords()) {
            try {
                // 调用产品服务获取商品信息
                ApiResponse<Object> productResponse = productFeignClient.getProductById(favorite.getSpuId());
                Object product = productResponse.getData();
                
                // 创建VO对象
                FavoriteVO vo = FavoriteVO.fromEntity(favorite, product);
                records.add(vo);
            } catch (Exception e) {
                // 如果获取商品信息失败，仍然创建VO，但product为null
                FavoriteVO vo = new FavoriteVO();
                vo.setId(favorite.getId());
                vo.setUserId(favorite.getUserId());
                vo.setSpuId(favorite.getSpuId());
                vo.setCreateTime(favorite.getCreateTime());
                vo.setUpdateTime(favorite.getUpdateTime());
                vo.setProduct(null);
                records.add(vo);
            }
        }
        
        resultPage.setRecords(records);
        return resultPage;
    }
    
    @Override
    public boolean batchRemoveFavorites(Long userId, Long[] spuIds) {
        QueryWrapper<DroneFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.in("spu_id", List.of(spuIds));
        int result = droneFavoriteMapper.delete(queryWrapper);
        return result > 0;
    }
}