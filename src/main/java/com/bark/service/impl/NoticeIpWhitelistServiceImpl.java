package com.bark.service.impl;

import com.bark.domain.NoticeIpWhitelist;
import com.bark.mapper.NoticeIpWhitelistMapper;
import com.bark.service.NoticeIpWhitelistService;
import com.bark.utils.IpCidrMatcher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 通知接口 IP 白名单服务实现
 */
@Service
public class NoticeIpWhitelistServiceImpl implements NoticeIpWhitelistService {

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_DISABLED = "DISABLED";

    private final NoticeIpWhitelistMapper whitelistMapper;

    public NoticeIpWhitelistServiceImpl(NoticeIpWhitelistMapper whitelistMapper) {
        this.whitelistMapper = whitelistMapper;
    }

    @Override
    public List<NoticeIpWhitelist> listAll() {
        return whitelistMapper.findAll();
    }

    @Override
    public NoticeIpWhitelist create(String cidr, String remark, String status, Long createdBy) {
        String normalized = IpCidrMatcher.normalize(cidr);
        if (!IpCidrMatcher.isValidIpOrCidr(normalized)) {
            throw new IllegalArgumentException("无效的 IP 或 CIDR 网段格式");
        }
        if (whitelistMapper.findByCidr(normalized) != null) {
            throw new IllegalArgumentException("该 IP 或网段已存在");
        }
        String finalStatus = StringUtils.hasText(status) ? status : STATUS_ACTIVE;
        validateStatus(finalStatus);

        NoticeIpWhitelist entity = NoticeIpWhitelist.builder()
                .cidr(normalized)
                .remark(remark != null ? remark.trim() : null)
                .status(finalStatus)
                .createdBy(createdBy)
                .build();
        whitelistMapper.insert(entity);
        NoticeIpWhitelist saved = whitelistMapper.findById(entity.getId());
        return saved != null ? saved : entity;
    }

    @Override
    public NoticeIpWhitelist update(Long id, String cidr, String remark, String status) {
        if (id == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        NoticeIpWhitelist existing = whitelistMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("白名单规则不存在");
        }
        String normalized = IpCidrMatcher.normalize(cidr);
        if (!IpCidrMatcher.isValidIpOrCidr(normalized)) {
            throw new IllegalArgumentException("无效的 IP 或 CIDR 网段格式");
        }
        NoticeIpWhitelist duplicate = whitelistMapper.findByCidr(normalized);
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new IllegalArgumentException("该 IP 或网段已存在");
        }
        String finalStatus = StringUtils.hasText(status) ? status : existing.getStatus();
        validateStatus(finalStatus);

        existing.setCidr(normalized);
        existing.setRemark(remark != null ? remark.trim() : null);
        existing.setStatus(finalStatus);
        whitelistMapper.update(existing);
        return whitelistMapper.findById(id);
    }

    @Override
    public boolean delete(Long id) {
        return whitelistMapper.deleteById(id) > 0;
    }

    @Override
    public boolean isWhitelisted(String clientIp) {
        if (!StringUtils.hasText(clientIp)) {
            return false;
        }
        List<NoticeIpWhitelist> activeRules = whitelistMapper.findAllActive();
        for (NoticeIpWhitelist rule : activeRules) {
            if (IpCidrMatcher.matches(clientIp, rule.getCidr())) {
                return true;
            }
        }
        return false;
    }

    private void validateStatus(String status) {
        if (!STATUS_ACTIVE.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw new IllegalArgumentException("无效的状态值，仅支持 ACTIVE 或 DISABLED");
        }
    }
}
