package com.bark.dto;

import com.bark.domain.NoticeApiKey;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建 API Key 响应（明文 apiKey 仅在创建时返回一次）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyCreateResponse {
    private String apiKey;
    private NoticeApiKey info;
}
