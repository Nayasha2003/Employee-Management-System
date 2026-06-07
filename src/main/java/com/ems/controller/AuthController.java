package com.ems.controller;

import com.ems.config.JwtUtil;
import com.ems.dto.ApiResponse;
import com.ems.dto.AuthDto;
import com.ems.entity.UserAccount;
import com.ems.repository.UserAccountRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login and token management")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserAccountRepository userAccountRepository;

    @PostMapping("/login")
    @Operation(summary = "Login and obtain JWT token")
    public ResponseEntity<ApiResponse<AuthDto.LoginResponse>> login(
            @Valid @RequestBody AuthDto.LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);

        UserAccount account = userAccountRepository.findByUsernameWithEmployee(request.getUsername())
                .orElseThrow();

        AuthDto.LoginResponse response = AuthDto.LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(account.getUsername())
                .role(account.getRole().name())
                .employeeId(account.getEmployee() != null ? account.getEmployee().getId() : null)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
