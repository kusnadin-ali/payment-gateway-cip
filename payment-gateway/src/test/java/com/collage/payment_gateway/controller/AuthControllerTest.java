package com.collage.payment_gateway.controller;

import com.collage.payment_gateway.util.JwtUtil;
import com.nimbusds.jose.JOSEException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = AuthController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        }
)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void generateToken_validCredentials_returnsToken() throws Exception {
        when(jwtUtil.generateToken("admin")).thenReturn("mocked.jwt.token");

        mockMvc.perform(post("/auth/token")
                        .param("username", "admin")
                        .param("password", "R@h4sia!")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked.jwt.token"));
    }

    @Test
    void generateToken_invalidUsername_returns401() throws Exception {
        mockMvc.perform(post("/auth/token")
                        .param("username", "wronguser")
                        .param("password", "R@h4sia!")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username or password"));
    }

    @Test
    void generateToken_invalidPassword_returns401() throws Exception {
        mockMvc.perform(post("/auth/token")
                        .param("username", "admin")
                        .param("password", "wrongpassword")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username or password"));
    }

    @Test
    void generateToken_joseException_propagates() throws Exception {
        when(jwtUtil.generateToken("admin")).thenThrow(new JOSEException("Sign error"));

        mockMvc.perform(post("/auth/token")
                        .param("username", "admin")
                        .param("password", "R@h4sia!")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isInternalServerError());
    }
}
