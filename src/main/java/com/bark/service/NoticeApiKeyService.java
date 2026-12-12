package com.bark.service;

import com.bark.domain.NoticeApiKey;
import com.bark.dto.ApiKeyCreateResponse;

import java.util.Date;
import java.util.List;

/**
 * 通知接口 API Key 服务
 */
public interface NoticeApiKeyService {

    /**
     * 为指定用户创建 API Key（明文仅返回一次）
     */
    ApiKeyCreateResponse createApiKey(Long userId, String name, Date expiresAt);

    /**
     * 查询指定用户的 API Key 列表
     */
    List<NoticeApiKey> listByUserId(Long userId);

    /**
     * 更新当前用户的 API Key 状态（ACTIVE / DISABLED）
     */
    boolean updateStatus(Long userId, Long id, String status);

    /**
     * 删除当前用户的 API Key
     */
    boolean deleteApiKey(Long userId, Long id);

    /**
     * 校验明文 API Key 是否有效（存在、ACTIVE、未过期），有效则记录最近使用信息并返回实体
     */
    NoticeApiKey authenticate(String rawApiKey, String clientIp);
}
