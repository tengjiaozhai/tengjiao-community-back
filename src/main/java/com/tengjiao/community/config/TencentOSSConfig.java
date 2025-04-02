package com.tengjiao.community.config;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 腾讯云对象存储配置类
 *
 * @author 沈鸣杰
 * @since 2024-05-21 10:26
 */

@Getter
@Setter
@ConfigurationProperties(prefix = "tengxunyun")
public class TencentOSSConfig {

    private String secretId;

    private String secretKey;

    /**
     * 区域
     */
    private String region;
    /**
     * 桶名称
     */
    private String bucketName;
    /**
     * url
     */
    private String url;
}
