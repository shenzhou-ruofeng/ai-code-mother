package com.example.aicodemother.controller;

import cn.hutool.core.util.IdUtil;
import com.example.aicodemother.common.BaseResponse;
import com.example.aicodemother.common.ResultUtils;
import com.example.aicodemother.constant.AppConstant;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {

    /**
     * 封面上传目录
     */
    private static final String COVER_UPLOAD_DIR = System.getProperty("user.dir") + "/tmp/upload/cover/";

    /**
     * 上传封面图片
     *
     * @param file 图片文件
     * @return 文件访问 URL
     */
    @PostMapping("/upload")
    public BaseResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "只支持上传图片文件");
        }
        // 校验文件大小（最大 5MB）
        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片大小不能超过 5MB");
        }
        try {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".png";
            String newFilename = IdUtil.fastSimpleUUID() + suffix;
            // 确保目录存在
            File dir = new File(COVER_UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // 保存文件
            File dest = new File(COVER_UPLOAD_DIR + newFilename);
            file.transferTo(dest);
            // 返回访问 URL（通过 /api/file/cover/ 访问）
            String url = AppConstant.CODE_DEPLOY_HOST.replace("/static", "") + "/file/cover/" + newFilename;
            log.info("封面图片上传成功：{}", url);
            return ResultUtils.success(url);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传失败");
        }
    }

    /**
     * 访问上传的封面图片
     */
    @GetMapping("/cover/{filename}")
    public ResponseEntity<Resource> getCover(@PathVariable String filename) {
        String filePath = COVER_UPLOAD_DIR + filename;
        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        String contentType = "image/png";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (filename.endsWith(".gif")) {
            contentType = "image/gif";
        } else if (filename.endsWith(".webp")) {
            contentType = "image/webp";
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }
}
