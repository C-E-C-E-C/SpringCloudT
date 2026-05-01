package org.example.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.product.dto.UploadResult;
import org.example.product.service.FileUploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器。
 */
@RestController
@RequestMapping("/api/upload")
@Tag(name = "文件上传")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    public FileUploadController(FileUploadService fileUploadService) {
        this.fileUploadService = fileUploadService;
    }

    /**
     * 上传单个文件。
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping("/single")
    @Operation(summary = "上传单个文件")
    public Result<UploadResult> uploadSingle(@RequestParam("file") MultipartFile file) {
        try {
            UploadResult result = fileUploadService.uploadFile(file);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        } catch (RuntimeException e) {
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传多个文件。
     *
     * @param files 文件数组
     * @return 上传结果列表
     */
    @PostMapping("/multiple")
    @Operation(summary = "上传多个文件")
    public Result<UploadResult[]> uploadMultiple(@RequestParam("files") MultipartFile[] files) {
        try {
            UploadResult[] results = fileUploadService.uploadFiles(files);
            return Result.success(results);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        } catch (RuntimeException e) {
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除OSS文件。
     *
     * @param objectName OSS对象名称
     * @return 是否成功
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除OSS文件")
    public Result<Boolean> deleteFile(@RequestParam("objectName") String objectName) {
        try {
            boolean success = fileUploadService.deleteFile(objectName);
            return Result.success(success);
        } catch (RuntimeException e) {
            return Result.fail("文件删除失败: " + e.getMessage());
        }
    }
}
