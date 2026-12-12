package com.bark.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 通知接口 IP 白名单实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeIpWhitelist implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String cidr;
    private String remark;

    /**
     * ACTIVE 或 DISABLED
     */
    private String status;

    private Long createdBy;
    private Date createdTime;
    private Date updatedTime;
}
