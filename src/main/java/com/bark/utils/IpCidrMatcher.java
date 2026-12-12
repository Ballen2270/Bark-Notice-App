package com.bark.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 精确 IP 与 CIDR 网段匹配及校验工具（支持 IPv4 与 IPv6）
 */
public final class IpCidrMatcher {

    private IpCidrMatcher() {
    }

    /**
     * 校验输入是否为合法的精确 IP 或 CIDR 网段（拒绝域名解析）
     */
    public static boolean isValidIpOrCidr(String input) {
        if (input == null) {
            return false;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String[] parts = trimmed.split("/", -1);
        if (parts.length > 2) {
            return false;
        }
        String ipPart = parts[0].trim();
        if (!isLiteralIp(ipPart)) {
            return false;
        }
        InetAddress addr = parseLiteralIp(ipPart);
        if (addr == null) {
            return false;
        }
        if (parts.length == 2) {
            int maxBits = addr.getAddress().length * 8;
            try {
                int prefix = Integer.parseInt(parts[1].trim());
                return prefix >= 0 && prefix <= maxBits;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * 规范化输入（去除首尾空白）
     */
    public static String normalize(String input) {
        return input == null ? null : input.trim();
    }

    /**
     * 判断客户端 IP 是否命中指定的精确 IP 或 CIDR 规则
     */
    public static boolean matches(String clientIp, String rule) {
        if (clientIp == null || rule == null) {
            return false;
        }
        String cleanClient = stripZoneId(clientIp.trim());
        String cleanRule = rule.trim();
        if (!isLiteralIp(cleanClient) || !isValidIpOrCidr(cleanRule)) {
            return false;
        }

        InetAddress clientAddr = parseLiteralIp(cleanClient);
        if (clientAddr == null) {
            return false;
        }

        String[] parts = cleanRule.split("/", -1);
        InetAddress ruleAddr = parseLiteralIp(parts[0].trim());
        if (ruleAddr == null) {
            return false;
        }

        byte[] clientBytes = normalizeMappedIpv4(clientAddr.getAddress());
        byte[] ruleBytes = normalizeMappedIpv4(ruleAddr.getAddress());

        int prefixLength;
        if (parts.length == 2) {
            prefixLength = Integer.parseInt(parts[1].trim());
            // 如果规则原本是 IPv4-mapped IPv6（::ffff:a.b.c.d/120）被归一化为 4 字节 IPv4，同步调整前缀长度
            if (ruleAddr.getAddress().length == 16 && ruleBytes.length == 4) {
                prefixLength = Math.max(0, prefixLength - 96);
            }
        } else {
            prefixLength = ruleBytes.length * 8;
        }

        if (clientBytes.length != ruleBytes.length) {
            return false;
        }

        int fullBytes = prefixLength / 8;
        int remainingBits = prefixLength % 8;

        for (int i = 0; i < fullBytes; i++) {
            if (clientBytes[i] != ruleBytes[i]) {
                return false;
            }
        }
        if (remainingBits > 0) {
            int mask = 0xFF << (8 - remainingBits);
            return (clientBytes[fullBytes] & mask) == (ruleBytes[fullBytes] & mask);
        }
        return true;
    }

    private static String stripZoneId(String ip) {
        int idx = ip.indexOf('%');
        return idx >= 0 ? ip.substring(0, idx) : ip;
    }

    /**
     * 仅允许纯字面量 IPv4/IPv6，防止 InetAddress.getByName 触发 DNS 解析
     */
    private static boolean isLiteralIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        // IPv4: 仅数字和点
        if (ip.indexOf(':') < 0) {
            String[] octets = ip.split("\\.", -1);
            if (octets.length != 4) {
                return false;
            }
            for (String octet : octets) {
                if (octet.isEmpty() || octet.length() > 3) {
                    return false;
                }
                for (int i = 0; i < octet.length(); i++) {
                    if (!Character.isDigit(octet.charAt(i))) {
                        return false;
                    }
                }
                int val = Integer.parseInt(octet);
                if (val < 0 || val > 255) {
                    return false;
                }
            }
            return true;
        }
        // IPv6: 仅十六进制字符、冒号和点（支持 IPv4-mapped）
        for (int i = 0; i < ip.length(); i++) {
            char c = ip.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex && c != ':' && c != '.') {
                return false;
            }
        }
        return true;
    }

    private static InetAddress parseLiteralIp(String ip) {
        try {
            return InetAddress.getByName(ip);
        } catch (UnknownHostException e) {
            return null;
        }
    }

    /**
     * 将 ::ffff:192.168.1.1 这类 IPv4-mapped IPv6 统一为 4 字节 IPv4
     */
    private static byte[] normalizeMappedIpv4(byte[] bytes) {
        if (bytes.length == 16) {
            boolean isMapped = true;
            for (int i = 0; i < 10; i++) {
                if (bytes[i] != 0) {
                    isMapped = false;
                    break;
                }
            }
            if (isMapped && bytes[10] == (byte) 0xFF && bytes[11] == (byte) 0xFF) {
                byte[] ipv4 = new byte[4];
                System.arraycopy(bytes, 12, ipv4, 0, 4);
                return ipv4;
            }
        }
        return bytes;
    }
}
