package com.bark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

/**
 * 创建 API Key 请求参数
 */
@Data
public class ApiKeyCreateParam {

    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100个字符")
    private String name;

    /**
     * 过期时间，为 null 表示永不过期
     */
    private Date expiresAt;
}
