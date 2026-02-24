package com.yukong.droneauditservice.controller;

import com.yukong.droneauditservice.pojo.entity.DroneAudit;
import com.yukong.droneauditservice.service.AuditService;
import com.yukong.dronecommon.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audits")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @PostMapping
    public ResponseEntity<ApiResponse<DroneAudit>> createAudit(@RequestBody DroneAudit audit) {
        boolean saved = auditService.save(audit);
        if (saved) {
            return ResponseEntity.ok(ApiResponse.success(audit));
        }
        return ResponseEntity.ok(ApiResponse.error("创建审核记录失败"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DroneAudit>> getAudit(@PathVariable Long id) {
        DroneAudit audit = auditService.getById(id);
        if (audit != null) {
            return ResponseEntity.ok(ApiResponse.success(audit));
        }
        return ResponseEntity.ok(ApiResponse.error("审核记录不存在"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DroneAudit>>> getAllAudits() {
        List<DroneAudit> audits = auditService.list();
        return ResponseEntity.ok(ApiResponse.success(audits));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DroneAudit>> updateAudit(@PathVariable Long id, @RequestBody DroneAudit audit) {
        audit.setId(id);
        boolean updated = auditService.updateById(audit);
        if (updated) {
            DroneAudit updatedAudit = auditService.getById(id);
            return ResponseEntity.ok(ApiResponse.success(updatedAudit));
        }
        return ResponseEntity.ok(ApiResponse.error("更新审核记录失败"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteAudit(@PathVariable Long id) {
        boolean deleted = auditService.removeById(id);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("删除审核记录失败"));
    }
}