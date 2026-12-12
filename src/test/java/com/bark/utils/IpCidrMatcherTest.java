package com.bark.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IpCidrMatcherTest {

    @Test
    void testValidIpAndCidr() {
        assertTrue(IpCidrMatcher.isValidIpOrCidr("127.0.0.1"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("127.0.0.1/32"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("192.168.0.0/16"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("172.16.0.0/12"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("10.0.0.0/8"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("::1"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("::1/128"));
        assertTrue(IpCidrMatcher.isValidIpOrCidr("fe80::/10"));

        assertFalse(IpCidrMatcher.isValidIpOrCidr(null));
        assertFalse(IpCidrMatcher.isValidIpOrCidr(""));
        assertFalse(IpCidrMatcher.isValidIpOrCidr("example.com"));
        assertFalse(IpCidrMatcher.isValidIpOrCidr("192.168.1.256"));
        assertFalse(IpCidrMatcher.isValidIpOrCidr("192.168.1.0/33"));
        assertFalse(IpCidrMatcher.isValidIpOrCidr("192.168.1.0/-1"));
        assertFalse(IpCidrMatcher.isValidIpOrCidr("::1/129"));
    }

    @Test
    void testMatchesIpv4ExactAndCidr() {
        assertTrue(IpCidrMatcher.matches("127.0.0.1", "127.0.0.1"));
        assertTrue(IpCidrMatcher.matches("127.0.0.1", "127.0.0.1/32"));
        assertFalse(IpCidrMatcher.matches("127.0.0.2", "127.0.0.1/32"));

        assertTrue(IpCidrMatcher.matches("192.168.1.50", "192.168.0.0/16"));
        assertTrue(IpCidrMatcher.matches("192.168.255.254", "192.168.0.0/16"));
        assertFalse(IpCidrMatcher.matches("192.169.0.1", "192.168.0.0/16"));

        // Docker default bridge & custom bridges
        assertTrue(IpCidrMatcher.matches("172.17.0.2", "172.16.0.0/12"));
        assertTrue(IpCidrMatcher.matches("172.31.255.1", "172.16.0.0/12"));
        assertFalse(IpCidrMatcher.matches("172.32.0.1", "172.16.0.0/12"));

        // IPv4-mapped IPv6 client IP matching IPv4 rule
        assertTrue(IpCidrMatcher.matches("::ffff:192.168.1.88", "192.168.1.0/24"));
    }

    @Test
    void testMatchesIpv6() {
        assertTrue(IpCidrMatcher.matches("::1", "::1/128"));
        assertTrue(IpCidrMatcher.matches("0:0:0:0:0:0:0:1", "::1/128"));
        assertFalse(IpCidrMatcher.matches("::2", "::1/128"));
        assertTrue(IpCidrMatcher.matches("fe80::1%eth0", "fe80::/10"));
    }
}
