package com.kaiming.uploadfile.controller;

import com.kaiming.uploadfile.dto.MergeDTO;
import com.kaiming.uploadfile.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * ClassName: UploadController
 * Package: com.kaiming.uploadfile.controller
 * Description:
 *
 * @Auther gongkaiming
 * @Create 2026/3/27 14:22
 * @Version 1.0
 */
@RestController
@RequestMapping("/api")
public class UploadController {
    
    @Autowired
    private UploadService uploadService;
    
    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String hash) {
        return uploadService.check(hash);
    }
    
    @PostMapping("/upload")
    public String upload(
            @RequestParam("file") MultipartFile File,
            @RequestParam("index") Integer index,
            @RequestParam("hash") String hash) throws Exception {
        uploadService.saveChunk(File, index, hash);
        
        return "ok";
    }
    
    @PostMapping("/merge")
    public String merge(@RequestBody MergeDTO mergeDTO) throws Exception {
        uploadService.merge(mergeDTO);
        return "ok";
    }
}
