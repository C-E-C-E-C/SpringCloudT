package org.example.product.service;

import org.example.product.dto.UploadResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口。
 */
public interface FileUploadService {

    /**
     * 上传单个文件。
     *
     * @param file 文件
     * @return 上传结果
     */
    UploadResult uploadFile(MultipartFile file);

    /**
     * 上传多个文件。
     *
     * @param files 文件列表
     * @return 上传结果列表
     */
    UploadResult[] uploadFiles(MultipartFile[] files);

    /**
     * 删除OSS文件。
     *
     * @param objectName OSS对象名称
     * @return 是否成功
     */
    boolean deleteFile(String objectName);
}
