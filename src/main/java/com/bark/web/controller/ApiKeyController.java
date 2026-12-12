package com.bark.web.controller;

import com.bark.core.BasicResponse;
import com.bark.domain.NoticeApiKey;
import com.bark.domain.User;
import com.bark.dto.ApiKeyCreateParam;
import com.bark.dto.ApiKeyCreateResponse;
import com.bark.dto.ApiKeyStatusParam;
import com.bark.service.NoticeApiKeyService;
import com.bark.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知接口 API Key 管理控制器（按当前登录账号隔离）
 */
@RestController
@RequestMapping("/api-key")
@Validated
public class ApiKeyController {

    private final NoticeApiKeyService noticeApiKeyService;
    private final UserService userService;

    public ApiKeyController(NoticeApiKeyService noticeApiKeyService, UserService userService) {
        this.noticeApiKeyService = noticeApiKeyService;
        this.userService = userService;
    }

    @GetMapping("/list")
    public BasicResponse<List<NoticeApiKey>> list() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return BasicResponse.errorToClient("用户未登录", null);
        }
        return BasicResponse.successToClient("获取 API Key 列表成功", noticeApiKeyService.listByUserId(currentUser.getId()));
    }

    @PostMapping("/create")
    public BasicResponse<ApiKeyCreateResponse> create(@Valid @RequestBody ApiKeyCreateParam param) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return BasicResponse.errorToClient("用户未登录", null);
        }
        try {
            ApiKeyCreateResponse res = noticeApiKeyService.createApiKey(
                    currentUser.getId(), param.getName(), param.getExpiresAt());
            return BasicResponse.successToClient("创建 API Key 成功", res);
        } catch (IllegalArgumentException e) {
            return BasicResponse.errorToClient(e.getMessage(), null);
        }
    }

    @PostMapping("/status")
    public BasicResponse<?> updateStatus(@Valid @RequestBody ApiKeyStatusParam param) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return BasicResponse.errorToClient("用户未登录", null);
        }
        try {
            boolean ok = noticeApiKeyService.updateStatus(currentUser.getId(), param.getId(), param.getStatus());
            return ok ? BasicResponse.successToClient("更新状态成功", null)
                    : BasicResponse.errorToClient("API Key 不存在或无权限", null);
        } catch (IllegalArgumentException e) {
            return BasicResponse.errorToClient(e.getMessage(), null);
        }
    }

    @DeleteMapping("/{id}")
    public BasicResponse<?> delete(@PathVariable("id") Long id) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return BasicResponse.errorToClient("用户未登录", null);
        }
        boolean ok = noticeApiKeyService.deleteApiKey(currentUser.getId(), id);
        return ok ? BasicResponse.successToClient("删除成功", null)
                : BasicResponse.errorToClient("API Key 不存在或无权限", null);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return userService.getUserByUsername(auth.getName());
    }
}
