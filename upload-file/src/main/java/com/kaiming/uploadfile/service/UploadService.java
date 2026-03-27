package com.kaiming.uploadfile.service;

import com.kaiming.uploadfile.dto.MergeDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * ClassName: UploadService
 * Package: com.kaiming.uploadfile.service
 * Description:
 *
 * @Auther gongkaiming
 * @Create 2026/3/27 14:23
 * @Version 1.0
 */
public interface UploadService {

    Map<String, Object> check(String hash);

    void saveChunk(MultipartFile file, Integer index, String hash) throws IOException;

    void merge(MergeDTO mergeDTO) throws Exception;
}
