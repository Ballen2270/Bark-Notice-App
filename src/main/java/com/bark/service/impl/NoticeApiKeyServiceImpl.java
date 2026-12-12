package com.bark.service.impl;

import com.bark.domain.NoticeApiKey;
import com.bark.dto.ApiKeyCreateResponse;
import com.bark.mapper.NoticeApiKeyMapper;
import com.bark.service.NoticeApiKeyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;

/**
 * 通知接口 API Key 服务实现
 */
@Slf4j
@Service
public class NoticeApiKeyServiceImpl implements NoticeApiKeyService {

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_DISABLED = "DISABLED";
    private static final String KEY_PREFIX_TAG = "bnk_";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final NoticeApiKeyMapper noticeApiKeyMapper;

    public NoticeApiKeyServiceImpl(NoticeApiKeyMapper noticeApiKeyMapper) {
        this.noticeApiKeyMapper = noticeApiKeyMapper;
    }

    @Override
    public ApiKeyCreateResponse createApiKey(Long userId, String name, Date expiresAt) {
        if (expiresAt != null && expiresAt.before(new Date())) {
            throw new IllegalArgumentException("过期时间必须晚于当前时间");
        }

        String rawKey = generateRawKey();
        String keyHash = sha256Hex(rawKey);
        String keyPrefix = rawKey.substring(0, Math.min(12, rawKey.length())) + "...";

        NoticeApiKey entity = NoticeApiKey.builder()
                .userId(userId)
                .name(name.trim())
                .keyPrefix(keyPrefix)
                .keyHash(keyHash)
                .status(STATUS_ACTIVE)
                .expiresAt(expiresAt)
                .build();

        noticeApiKeyMapper.insert(entity);
        NoticeApiKey saved = noticeApiKeyMapper.findByIdAndUserId(entity.getId(), userId);
        return new ApiKeyCreateResponse(rawKey, saved != null ? saved : entity);
    }

    @Override
    public List<NoticeApiKey> listByUserId(Long userId) {
        return noticeApiKeyMapper.findByUserId(userId);
    }

    @Override
    public boolean updateStatus(Long userId, Long id, String status) {
        if (!STATUS_ACTIVE.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw new IllegalArgumentException("无效的状态值，仅支持 ACTIVE 或 DISABLED");
        }
        return noticeApiKeyMapper.updateStatusByIdAndUserId(id, userId, status) > 0;
    }

    @Override
    public boolean deleteApiKey(Long userId, Long id) {
        return noticeApiKeyMapper.deleteByIdAndUserId(id, userId) > 0;
    }

    @Override
    public NoticeApiKey authenticate(String rawApiKey, String clientIp) {
        if (!StringUtils.hasText(rawApiKey) || !rawApiKey.startsWith(KEY_PREFIX_TAG)) {
            return null;
        }
        String hash = sha256Hex(rawApiKey);
        NoticeApiKey key = noticeApiKeyMapper.findByKeyHash(hash);
        if (key == null) {
            return null;
        }
        if (!STATUS_ACTIVE.equals(key.getStatus())) {
            return null;
        }
        Date now = new Date();
        if (key.getExpiresAt() != null && !key.getExpiresAt().after(now)) {
            return null;
        }
        try {
            noticeApiKeyMapper.updateLastUsed(key.getId(), now, clientIp);
        } catch (Exception e) {
            log.warn("更新 API Key 最近使用信息失败, id={}", key.getId(), e);
        }
        return key;
    }

    private String generateRawKey() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return KEY_PREFIX_TAG + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
