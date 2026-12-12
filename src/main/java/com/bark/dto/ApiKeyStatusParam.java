package com.bark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新 API Key 状态请求参数
 */
@Data
public class ApiKeyStatusParam {

    @NotNull(message = "ID不能为空")
    private Long id;

    @NotBlank(message = "状态不能为空")
    private String status;
}
