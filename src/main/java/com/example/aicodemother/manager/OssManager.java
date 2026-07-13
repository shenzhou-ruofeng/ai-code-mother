package com.example.aicodemother.manager;

import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.example.aicodemother.config.OssClientConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Date;

/**
 * OSS对象存储管理器
 * 负责与阿里云OSS进行交互，提供文件上传、删除等基础能力，不包含业务逻辑
 */
@Slf4j
@Component
public class OssManager {

    private final OSS ossClient;
    private final OssClientConfig ossConfig;

    public OssManager(OSS ossClient, OssClientConfig ossConfig) {
        this.ossClient = ossClient;
        this.ossConfig = ossConfig;
    }

    /**
     * 上传本地文件到OSS
     *
     * @param file      本地文件
     * @param objectKey OSS存储路径（如 "cover/2025/abc.png"）
     * @return 文件访问URL，上传失败返回null
     */
    public String uploadFile(File file, String objectKey) {
        if (!isOssAvailable() || file == null || !file.exists()) {
            return null;
        }
        try {
            ossClient.putObject(ossConfig.getBucketName(), objectKey, file);
            log.info("文件上传成功: {} -> {}", file.getAbsolutePath(), objectKey);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("文件上传失败: {} -> {}", file.getAbsolutePath(), objectKey, e);
            return null;
        }
    }

    /**
     * 上传字节数组到OSS
     *
     * @param data      文件字节数据
     * @param objectKey OSS存储路径
     * @return 文件访问URL，上传失败返回null
     */
    public String uploadBytes(byte[] data, String objectKey) {
        if (!isOssAvailable() || data == null || data.length == 0) {
            return null;
        }
        try {
            ossClient.putObject(ossConfig.getBucketName(), objectKey, new ByteArrayInputStream(data));
            log.info("字节数据上传成功: size={}, objectKey={}", data.length, objectKey);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("字节数据上传失败: objectKey={}", objectKey, e);
            return null;
        }
    }

    /**
     * 上传InputStream到OSS
     *
     * @param inputStream 输入流
     * @param objectKey   OSS存储路径
     * @return 文件访问URL，上传失败返回null
     */
    public String uploadStream(InputStream inputStream, String objectKey) {
        if (!isOssAvailable() || inputStream == null) {
            return null;
        }
        try {
            ossClient.putObject(ossConfig.getBucketName(), objectKey, inputStream);
            log.info("流式上传成功: objectKey={}", objectKey);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("流式上传失败: objectKey={}", objectKey, e);
            return null;
        }
    }

    /**
     * 从OSS删除文件
     *
     * @param objectKey OSS存储路径
     */
    public void deleteFile(String objectKey) {
        if (!isOssAvailable() || StrUtil.isBlank(objectKey)) {
            return;
        }
        try {
            ossClient.deleteObject(ossConfig.getBucketName(), objectKey);
            log.info("文件删除成功: objectKey={}", objectKey);
        } catch (Exception e) {
            log.error("文件删除失败: objectKey={}", objectKey, e);
        }
    }

    /**
     * 获取文件访问URL（默认1小时有效期）
     *
     * @param objectKey OSS存储路径
     * @return 带签名的访问URL
     */
    public String getFileUrl(String objectKey) {
        if (!isOssAvailable()) {
            return null;
        }
        // 1小时有效期
        Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
        return ossClient.generatePresignedUrl(ossConfig.getBucketName(), objectKey, expiration).toString();
    }

    /**
     * 获取文件访问URL（自定义有效期）
     *
     * @param objectKey   OSS存储路径
     * @param expireMillis 有效期（毫秒）
     * @return 带签名的访问URL
     */
    public String getFileUrl(String objectKey, long expireMillis) {
        if (!isOssAvailable()) {
            return null;
        }
        Date expiration = new Date(System.currentTimeMillis() + expireMillis);
        return ossClient.generatePresignedUrl(ossConfig.getBucketName(), objectKey, expiration).toString();
    }

    /**
     * 检查OSS是否可用
     */
    private boolean isOssAvailable() {
        if (!ossConfig.isEnable()) {
            log.warn("OSS未启用");
            return false;
        }
        if (ossClient == null) {
            log.warn("OSS客户端未初始化");
            return false;
        }
        return true;
    }
}
