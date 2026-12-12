package com.bark.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 通知接口安全配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "notice")
public class NoticeSecurityProperties {

    /**
     * 是否信任反向代理头（X-Forwarded-For / X-Real-IP）
     */
    private boolean trustProxyHeaders = false;
}
