package com.enterprisebank.api.auth;

import com.enterprisebank.api.security.BankUserDetails;
import com.enterprisebank.api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long expirationMinutes;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          @Value("${bank.security.jwt-expiration-minutes}") long expirationMinutes) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.expirationMinutes = expirationMinutes;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        var principal = (BankUserDetails) authentication.getPrincipal();
        return new LoginResponse(
                jwtService.generateToken(principal),
                "Bearer",
                expirationMinutes,
                principal.getUsername(),
                principal.getAuthorities().stream().map(Object::toString).toList());
    }
}
