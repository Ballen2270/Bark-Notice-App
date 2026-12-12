package com.bark.service.impl;

import com.bark.domain.NoticeApiKey;
import com.bark.dto.ApiKeyCreateResponse;
import com.bark.mapper.NoticeApiKeyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoticeApiKeyServiceImplTest {

    @Mock
    private NoticeApiKeyMapper mapper;

    private NoticeApiKeyServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new NoticeApiKeyServiceImpl(mapper);
    }

    @Test
    void testCreateNeverExpiringKey() {
        when(mapper.insert(any(NoticeApiKey.class))).thenAnswer(inv -> {
            NoticeApiKey k = inv.getArgument(0);
            k.setId(10L);
            return 1;
        });
        when(mapper.findByIdAndUserId(10L, 1L)).thenReturn(null);

        ApiKeyCreateResponse res = service.createApiKey(1L, "AI Alert", null);
        assertNotNull(res.getApiKey());
        assertTrue(res.getApiKey().startsWith("bnk_"));
        assertEquals(1L, res.getInfo().getUserId());
        assertNull(res.getInfo().getExpiresAt());
        assertEquals("ACTIVE", res.getInfo().getStatus());

        ArgumentCaptor<NoticeApiKey> captor = ArgumentCaptor.forClass(NoticeApiKey.class);
        verify(mapper).insert(captor.capture());
        assertEquals(NoticeApiKeyServiceImpl.sha256Hex(res.getApiKey()), captor.getValue().getKeyHash());
    }

    @Test
    void testCreatePastExpirationRejected() {
        Date past = new Date(System.currentTimeMillis() - 60_000);
        assertThrows(IllegalArgumentException.class, () -> service.createApiKey(1L, "Expired", past));
    }

    @Test
    void testAuthenticateValidAndExpiredAndDisabled() {
        String rawKey = "bnk_test_valid_key_1234567890";
        String hash = NoticeApiKeyServiceImpl.sha256Hex(rawKey);

        NoticeApiKey active = NoticeApiKey.builder()
                .id(1L).userId(1L).status("ACTIVE").expiresAt(null).keyHash(hash).build();
        when(mapper.findByKeyHash(hash)).thenReturn(active);

        NoticeApiKey auth = service.authenticate(rawKey, "1.2.3.4");
        assertNotNull(auth);
        verify(mapper).updateLastUsed(eq(1L), any(Date.class), eq("1.2.3.4"));

        // Disabled key
        active.setStatus("DISABLED");
        assertNull(service.authenticate(rawKey, "1.2.3.4"));

        // Expired key
        active.setStatus("ACTIVE");
        active.setExpiresAt(new Date(System.currentTimeMillis() - 1000));
        assertNull(service.authenticate(rawKey, "1.2.3.4"));

        // Non-prefixed key
        assertNull(service.authenticate("invalid_token", "1.2.3.4"));
    }
}
