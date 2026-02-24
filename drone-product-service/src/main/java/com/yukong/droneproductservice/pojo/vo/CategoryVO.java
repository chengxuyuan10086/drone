package com.yukong.droneproductservice.pojo.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CategoryVO {
    private Long id;
    private String name;
    private Long parentId;
    private Integer depth;
    private String keywords;
    private Integer sort;
    private String icon;
    private Integer enable;
    private Integer isParent;
    private Integer isDisplay;
    private Date createTime;
    private Date updateTime;
    
    // 子分类列表
    private List<CategoryVO> children;
}