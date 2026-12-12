package com.bark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * IP 白名单新增/更新请求参数
 */
@Data
public class IpWhitelistParam {

    private Long id;

    @NotBlank(message = "IP或网段不能为空")
    @Size(max = 64, message = "IP或网段长度不能超过64个字符")
    private String cidr;

    @Size(max = 120, message = "备注长度不能超过120个字符")
    private String remark;

    private String status;
}
