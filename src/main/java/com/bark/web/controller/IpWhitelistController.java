package com.bark.web.controller;

import com.bark.core.BasicResponse;
import com.bark.domain.NoticeIpWhitelist;
import com.bark.domain.User;
import com.bark.dto.IpWhitelistParam;
import com.bark.service.NoticeIpWhitelistService;
import com.bark.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知接口 IP 白名单管理控制器（全局共享）
 */
@RestController
@RequestMapping("/ip-whitelist")
@Validated
public class IpWhitelistController {

    private final NoticeIpWhitelistService whitelistService;
    private final UserService userService;

    public IpWhitelistController(NoticeIpWhitelistService whitelistService, UserService userService) {
        this.whitelistService = whitelistService;
        this.userService = userService;
    }

    @GetMapping("/list")
    public BasicResponse<List<NoticeIpWhitelist>> list() {
        return BasicResponse.successToClient("获取 IP 白名单成功", whitelistService.listAll());
    }

    @PostMapping("/create")
    public BasicResponse<NoticeIpWhitelist> create(@Valid @RequestBody IpWhitelistParam param) {
        User currentUser = getCurrentUser();
        Long createdBy = currentUser != null ? currentUser.getId() : null;
        try {
            NoticeIpWhitelist created = whitelistService.create(
                    param.getCidr(), param.getRemark(), param.getStatus(), createdBy);
            return BasicResponse.successToClient("新增 IP 白名单成功", created);
        } catch (IllegalArgumentException e) {
            return BasicResponse.errorToClient(e.getMessage(), null);
        }
    }

    @PostMapping("/update")
    public BasicResponse<NoticeIpWhitelist> update(@Valid @RequestBody IpWhitelistParam param) {
        try {
            NoticeIpWhitelist updated = whitelistService.update(
                    param.getId(), param.getCidr(), param.getRemark(), param.getStatus());
            return BasicResponse.successToClient("更新 IP 白名单成功", updated);
        } catch (IllegalArgumentException e) {
            return BasicResponse.errorToClient(e.getMessage(), null);
        }
    }

    @DeleteMapping("/{id}")
    public BasicResponse<?> delete(@PathVariable("id") Long id) {
        boolean ok = whitelistService.delete(id);
        return ok ? BasicResponse.successToClient("删除成功", null)
                : BasicResponse.errorToClient("白名单规则不存在", null);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return userService.getUserByUsername(auth.getName());
    }
}
