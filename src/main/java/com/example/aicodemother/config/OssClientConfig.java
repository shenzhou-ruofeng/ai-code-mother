package com.example.aicodemother.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云OSS客户端配置类
 */
@Configuration
@ConfigurationProperties(prefix = "aliyun.oss")
@Data
public class OssClientConfig {

    /** 是否启用OSS */
    private boolean enable;

    /** OSS访问端点 */
    private String endpoint;

    /** 访问密钥ID */
    private String accessKeyId;

    /** 访问密钥Secret */
    private String accessKeySecret;

    /** 存储空间名称 */
    private String bucketName;

    /** OSS区域 */
    private String region;

    /**
     * 创建OSS客户端Bean
     * 如果enable为false，则返回null（依赖注入时需注意处理）
     *
     * @return OSS客户端实例，未启用时返回null
     */
    @Bean
    public OSS ossClient() {
        if (!enable) {
            return null;
        }
        return new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }
}
