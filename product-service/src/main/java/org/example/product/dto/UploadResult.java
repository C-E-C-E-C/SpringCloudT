package org.example.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文件上传结果。
 */
@Data
@Schema(description = "文件上传结果")
public class UploadResult {

    /**
     * 文件访问URL。
     */
    @Schema(description = "文件访问URL")
    private String url;

    /**
     * 文件名。
     */
    @Schema(description = "文件名")
    private String filename;

    /**
     * 文件大小（字节）。
     */
    @Schema(description = "文件大小（字节）")
    private Long size;

    /**
     * OSS对象名称。
     */
    @Schema(description = "OSS对象名称")
    private String objectName;

    public UploadResult(String url, String filename, Long size, String objectName) {
        this.url = url;
        this.filename = filename;
        this.size = size;
        this.objectName = objectName;
    }

    public static UploadResult success(String url, String filename, Long size, String objectName) {
        return new UploadResult(url, filename, size, objectName);
    }
}
