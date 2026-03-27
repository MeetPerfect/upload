package com.kaiming.uploadfile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: MergeDTO
 * Package: com.kaiming.uploadfile.dto
 * Description:
 *
 * @Auther gongkaiming
 * @Create 2026/3/27 14:25
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MergeDTO {
    
    private String hash;
    private String fileName;
    private Integer total;
}
