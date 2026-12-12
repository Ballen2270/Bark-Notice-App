-- API Key 表（按用户账号隔离）
CREATE TABLE IF NOT EXISTS `notice_api_key` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL COMMENT '所属用户ID',
    `name` varchar(100) NOT NULL COMMENT 'API Key 名称/备注',
    `key_prefix` varchar(24) NOT NULL COMMENT 'Key 前缀掩码（用于列表展示）',
    `key_hash` varchar(64) NOT NULL COMMENT 'Key SHA-256 哈希值',
    `status` varchar(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，DISABLED-禁用',
    `expires_at` datetime DEFAULT NULL COMMENT '过期时间，NULL表示永不过期',
    `last_used_at` datetime DEFAULT NULL COMMENT '最近使用时间',
    `last_used_ip` varchar(64) DEFAULT NULL COMMENT '最近使用IP',
    `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notice_api_key_hash` (`key_hash`),
    KEY `idx_notice_api_key_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知接口 API Key 表';

-- IP 白名单表（全局共享，支持精确 IP 与 CIDR 网段）
CREATE TABLE IF NOT EXISTS `notice_ip_whitelist` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `cidr` varchar(64) NOT NULL COMMENT '精确IP或CIDR网段（如 192.168.1.50、172.16.0.0/12）',
    `remark` varchar(120) DEFAULT NULL COMMENT '备注',
    `status` varchar(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，DISABLED-禁用',
    `created_by` bigint DEFAULT NULL COMMENT '创建人用户ID',
    `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notice_ip_whitelist_cidr` (`cidr`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知接口 IP 白名单表';

-- 默认预置本机回环白名单（可禁用），防止升级后本机 Webhook 失效
INSERT IGNORE INTO `notice_ip_whitelist` (`cidr`, `remark`, `status`) VALUES
    ('127.0.0.1/32', 'Localhost IPv4', 'ACTIVE'),
    ('::1/128', 'Localhost IPv6', 'ACTIVE');
