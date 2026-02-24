package com.yukong.dronemedialibraryservice.controller;

import com.yukong.dronemedialibraryservice.util.FileImportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/import")
@CrossOrigin(origins = "*")
public class FileImportController {
    
    @Autowired
    private FileImportUtil fileImportUtil;
    
    /**
     * 从指定文件夹导入文件
     */
    @PostMapping("/folder")
    public ResponseEntity<String> importFilesFromFolder(
            @RequestParam("folderPath") String folderPath,
            @RequestParam(value = "category", defaultValue = "default") String category,
            @RequestParam(value = "uploaderId", defaultValue = "0") Long uploaderId) {
        try {
            int importedCount = fileImportUtil.importFilesFromFolder(folderPath, category, uploaderId);
            return ResponseEntity.ok("成功导入 " + importedCount + " 个文件");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("导入失败: " + e.getMessage());
        }
    }
}