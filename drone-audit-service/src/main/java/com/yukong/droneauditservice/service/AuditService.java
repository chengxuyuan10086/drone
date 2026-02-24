package com.yukong.droneauditservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.droneauditservice.pojo.entity.DroneAudit;

public interface AuditService extends IService<DroneAudit> {
    
    /**
     * 分页查询审核记录
     * @param page 分页参数
     * @param businessId 业务ID
     * @param businessType 业务类型
     * @param status 审核状态
     * @return 审核记录分页结果
     */
    IPage<DroneAudit> getAuditPage(Page<DroneAudit> page, Long businessId, Integer businessType, Integer status);
    
    /**
     * 提交审核
     * @param audit 审核记录
     * @return 是否提交成功
     */
    boolean submitAudit(DroneAudit audit);
    
    /**
     * 审核处理
     * @param id 审核记录ID
     * @param status 审核状态 1:通过 2:拒绝
     * @param remark 审核备注
     * @param auditor 审核人
     * @return 是否处理成功
     */
    boolean processAudit(Long id, Integer status, String remark, String auditor);
    
    /**
     * 根据业务ID和类型查询最新的审核记录
     * @param businessId 业务ID
     * @param businessType 业务类型
     * @return 审核记录
     */
    DroneAudit getLatestAuditByBusiness(Long businessId, Integer businessType);
}