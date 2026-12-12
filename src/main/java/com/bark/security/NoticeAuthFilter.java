package com.bark.security;

import com.bark.domain.NoticeApiKey;
import com.bark.properties.NoticeSecurityProperties;
import com.bark.service.NoticeApiKeyService;
import com.bark.service.NoticeIpWhitelistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * /notice/** 接口鉴权过滤器：
 * 1. 已有 JWT 登录态 -> 放行
 * 2. 客户端 IP 命中全局启用白名单 -> 放行
 * 3. Authorization: Bearer <API_KEY> 校验通过 -> 放行
 * 4. 否则返回 401
 */
public class NoticeAuthFilter extends OncePerRequestFilter {

    private final NoticeApiKeyService noticeApiKeyService;
    private final NoticeIpWhitelistService noticeIpWhitelistService;
    private final NoticeSecurityProperties noticeSecurityProperties;

    public NoticeAuthFilter(NoticeApiKeyService noticeApiKeyService,
                            NoticeIpWhitelistService noticeIpWhitelistService,
                            NoticeSecurityProperties noticeSecurityProperties) {
        this.noticeApiKeyService = noticeApiKeyService;
        this.noticeIpWhitelistService = noticeIpWhitelistService;
        this.noticeSecurityProperties = noticeSecurityProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !("/notice".equals(path) || path.startsWith("/notice/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();
        if (existingAuth != null && existingAuth.isAuthenticated()) {
            chain.doFilter(request, response);
            return;
        }

        String clientIp = resolveClientIp(request);

        // 1. 优先检查全局 IP 白名单
        if (noticeIpWhitelistService.isWhitelisted(clientIp)) {
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "whitelist:" + clientIp, null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_WHITELIST")));
            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(request, response);
            return;
        }

        // 2. 校验 Authorization: Bearer <API_KEY>
        String rawApiKey = extractBearerToken(request);
        NoticeApiKey apiKey = noticeApiKeyService.authenticate(rawApiKey, clientIp);
        if (apiKey != null) {
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "apikey:" + apiKey.getId(), null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_API_KEY")));
            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(request, response);
            return;
        }

        // 3. 鉴权失败，直接返回 401
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"code\":\"999999\",\"msg\":\"未授权，请提供有效的 API Key 或将来源 IP 加入白名单\",\"data\":null}");
    }

    private String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (noticeSecurityProperties.isTrustProxyHeaders()) {
            String xff = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(xff) && !"unknown".equalsIgnoreCase(xff)) {
                int commaIdx = xff.indexOf(',');
                return (commaIdx > 0 ? xff.substring(0, commaIdx) : xff).trim();
            }
            String realIp = request.getHeader("X-Real-IP");
            if (StringUtils.hasText(realIp) && !"unknown".equalsIgnoreCase(realIp)) {
                return realIp.trim();
            }
        }
        return request.getRemoteAddr();
    }
}
