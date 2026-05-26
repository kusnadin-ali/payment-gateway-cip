package com.collage.payment_gateway.controller;

import com.collage.payment_gateway.constant.ApiConstant;
import com.collage.payment_gateway.util.JwtUtil;
import com.nimbusds.jose.JOSEException;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/token")
    public ResponseEntity<?> generateToken(
            @Parameter(example = "admin") @RequestParam String username,
            @Parameter(example = "R@h4sia!") @RequestParam String password
    ) throws JOSEException {
        if (!ApiConstant.AuthConstant.USERNAME.equals(username) || !ApiConstant.AuthConstant.PASSWORD.equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", ApiConstant.AuthConstant.INVALID_CREDENTIALS));
        }

        String token = jwtUtil.generateToken(username);
        return ResponseEntity.ok(Map.of("token", token));
    }
}
