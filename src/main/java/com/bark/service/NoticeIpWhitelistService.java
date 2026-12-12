package com.bark.service;

import com.bark.domain.NoticeIpWhitelist;

import java.util.List;

/**
 * 通知接口 IP 白名单服务（全局共享）
 */
public interface NoticeIpWhitelistService {

    List<NoticeIpWhitelist> listAll();

    NoticeIpWhitelist create(String cidr, String remark, String status, Long createdBy);

    NoticeIpWhitelist update(Long id, String cidr, String remark, String status);

    boolean delete(Long id);

    /**
     * 判断客户端 IP 是否命中任意启用中的白名单规则
     */
    boolean isWhitelisted(String clientIp);
}
