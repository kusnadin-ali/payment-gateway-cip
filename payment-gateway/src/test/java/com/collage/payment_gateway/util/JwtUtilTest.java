package com.collage.payment_gateway.util;

import com.nimbusds.jose.JOSEException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-for-unit-testing-1234567890ab");
    }

    @Test
    void generateToken_returnsNonNullToken() throws JOSEException {
        String token = jwtUtil.generateToken("admin");

        assertThat(token).isNotNull();
        assertThat(token).isNotBlank();
    }

    @Test
    void generateToken_returnsJwtFormatToken() throws JOSEException {
        String token = jwtUtil.generateToken("admin");

        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);
    }

    @Test
    void generateToken_differentSubjectsReturnDifferentTokens() throws JOSEException {
        String token1 = jwtUtil.generateToken("admin");
        String token2 = jwtUtil.generateToken("user");

        assertThat(token1).isNotEqualTo(token2);
    }
}
