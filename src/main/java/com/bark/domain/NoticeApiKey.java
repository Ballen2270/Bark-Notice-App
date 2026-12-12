package com.bark.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 通知接口 API Key 实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeApiKey implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String name;
    private String keyPrefix;

    @JsonIgnore
    private String keyHash;

    /**
     * ACTIVE 或 DISABLED
     */
    private String status;

    /**
     * 过期时间，null 表示永不过期
     */
    private Date expiresAt;
    private Date lastUsedAt;
    private String lastUsedIp;
    private Date createdTime;
    private Date updatedTime;
}
