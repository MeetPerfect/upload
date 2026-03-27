package com.kaiming.uploadfile.service.impl;

import com.kaiming.uploadfile.dto.MergeDTO;
import com.kaiming.uploadfile.service.UploadService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ClassName: UploadServiceImpl
 * Package: com.kaiming.uploadfile.service.impl
 * Description:
 *
 * @Auther gongkaiming
 * @Create 2026/3/27 14:24
 * @Version 1.0
 */
@Service
public class UploadServiceImpl implements UploadService {

    private final String BASE_PATH = "D:/upload/";

    /**
     * 检查已经上传的分片
     * @param hash
     * @return
     */
    @Override
    public Map<String, Object> check(String hash) {
        File dir = new File(BASE_PATH + hash);
        List<Integer> uploaded  = new ArrayList<>();
        if (dir.exists()) {
            for (File file : dir.listFiles()) {
                uploaded.add(Integer.parseInt(file.getName()));
            }
        }
        return Map.of("uploaded", uploaded);
    }


    /**
     * 保存分片
     * @param file
     * @param index
     * @param hash
     */
    @Override
    public void saveChunk(MultipartFile file, Integer index, String hash) throws IOException {
        File dir = new File(BASE_PATH + hash);

        if (!dir.exists()) dir.mkdirs();

        File chunkFile = new File(dir, String.valueOf(index));
        file.transferTo(chunkFile);
    }

    /**
     * 合并分片
     * @param mergeDTO
     */
    @Override
    public void merge(MergeDTO mergeDTO) throws Exception{
        File dir = new File(BASE_PATH + mergeDTO.getHash());
        File output = new File(BASE_PATH + mergeDTO.getFileName());
        
        try(FileOutputStream fos = new FileOutputStream(output, true)) {
            for (Integer i = 0; i < mergeDTO.getTotal(); i++) {
                File chunk = new File(dir, String.valueOf(i));
                Files.copy(chunk.toPath(), fos);
                chunk.delete();
            }
        }
        dir.delete();
    }
}
