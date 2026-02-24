package com.yukong.droneauditservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.droneauditservice.mapper.DroneAuditMapper;
import com.yukong.droneauditservice.pojo.entity.DroneAudit;
import com.yukong.droneauditservice.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AuditServiceImpl extends ServiceImpl<DroneAuditMapper, DroneAudit> implements AuditService {
    
    @Autowired
    private DroneAuditMapper droneAuditMapper;
    
    @Override
    public IPage<DroneAudit> getAuditPage(Page<DroneAudit> page, Long businessId, Integer businessType, Integer status) {
        QueryWrapper<DroneAudit> queryWrapper = new QueryWrapper<>();
        
        if (businessId != null) {
            queryWrapper.eq("business_id", businessId);
        }
        
        if (businessType != null) {
            queryWrapper.eq("business_type", businessType);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        
        return droneAuditMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public boolean submitAudit(DroneAudit audit) {
        audit.setStatus(0); // 设置为待审核状态
        audit.setCreateTime(new Date());
        audit.setUpdateTime(new Date());
        return this.save(audit);
    }
    
    @Override
    public boolean processAudit(Long id, Integer status, String remark, String auditor) {
        DroneAudit audit = droneAuditMapper.selectById(id);
        if (audit == null) {
            return false;
        }
        
        audit.setStatus(status);
        audit.setRemark(remark);
        audit.setAuditor(auditor);
        audit.setAuditTime(new Date());
        audit.setUpdateTime(new Date());
        
        return droneAuditMapper.updateById(audit) > 0;
    }
    
    @Override
    public DroneAudit getLatestAuditByBusiness(Long businessId, Integer businessType) {
        QueryWrapper<DroneAudit> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("business_id", businessId)
                .eq("business_type", businessType)
                .orderByDesc("create_time")
                .last("LIMIT 1");
        
        return droneAuditMapper.selectOne(queryWrapper);
    }
}