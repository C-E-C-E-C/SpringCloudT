package org.example.product.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import org.example.product.dto.UploadResult;
import org.example.product.service.FileUploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传服务实现。
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {

    private final OSS ossClient;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.domain}")
    private String domain;

    @Value("${aliyun.oss.base-path}")
    private String basePath;

    public FileUploadServiceImpl(OSS ossClient) {
        this.ossClient = ossClient;
    }

    @Override
    public UploadResult uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = getExtension(originalFilename);
            String objectName = generateObjectName(extension);

            InputStream inputStream = file.getInputStream();
            long fileSize = file.getSize();

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(fileSize);
            metadata.setContentType(file.getContentType());
            metadata.setContentDisposition("inline; filename=\"" + originalFilename + "\"");

            // 上传到OSS
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream, metadata);
            ossClient.putObject(putObjectRequest);

            // 构建访问URL
            String url = buildUrl(objectName);

            return UploadResult.success(url, originalFilename, fileSize, objectName);

        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public UploadResult[] uploadFiles(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("文件列表不能为空");
        }

        List<UploadResult> results = new ArrayList<>();
        for (MultipartFile file : files) {
            results.add(uploadFile(file));
        }
        return results.toArray(new UploadResult[0]);
    }

    @Override
    public boolean deleteFile(String objectName) {
        if (objectName == null || objectName.isEmpty()) {
            return false;
        }
        try {
            ossClient.deleteObject(bucketName, objectName);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取文件扩展名。
     *
     * @param filename 文件名
     * @return 扩展名
     */
    private String getExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 生成OSS对象名称。
     *
     * @param extension 文件扩展名
     * @return 对象名称
     */
    private String generateObjectName(String extension) {
        // 日期路径: product/2025/01/15/UUID.ext
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return basePath + datePath + "/" + uuid + (extension.isEmpty() ? "" : "." + extension);
    }

    /**
     * 构建文件访问URL。
     *
     * @param objectName 对象名称
     * @return 完整的访问URL
     */
    private String buildUrl(String objectName) {
        return domain + "/" + objectName;
    }
}
