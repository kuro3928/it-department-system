package com.example.itdept.controller;

import com.example.itdept.dto.AuthRequest;
import com.example.itdept.dto.AuthResponse;
import com.example.itdept.model.Role;
import com.example.itdept.model.User;
import com.example.itdept.repository.RoleRepository;
import com.example.itdept.repository.UserRepository;
import com.example.itdept.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, login, refresh token and logout")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, RoleRepository roleRepository,
                          BCryptPasswordEncoder encoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user with USER role")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest request) {
        log.info("Registration attempt for: {}", request.getUsername());

        if (userRepository.findByUsername(request.getUsername()) != null) {
            log.warn("Registration failed — username already exists: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User already exists");
        }

        Role userRole = roleRepository.findByName("USER").orElseGet(() -> {
            Role r = new Role("USER");
            return roleRepository.save(r);
        });

        User user = User.builder()
                .username(request.getUsername())
                .password(encoder.encode(request.getPassword()))
                .enabled(true)
                .roles(Set.of(userRole))
                .build();
        userRepository.save(user);

        log.info("User registered: {}", request.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Returns a JWT access token in response body and sets cookies")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request, HttpServletResponse response) {
        log.info("Login attempt for: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername());
        if (user == null || !encoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed — invalid credentials for: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        String accessToken  = jwtUtil.generateToken(user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        addCookie(response, "access_token",  accessToken,  24 * 60 * 60);
        addCookie(response, "refresh_token", refreshToken, 7 * 24 * 60 * 60);

        log.info("Login successful for: {}", request.getUsername());
        return ResponseEntity.ok(new AuthResponse(accessToken, user.getUsername(), "Login successful"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Uses refresh token cookie to issue a new access token")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = extractCookie(request, "refresh_token");

        if (refreshToken == null || !jwtUtil.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid or missing refresh token");
        }

        String username = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username);

        if (user == null || !refreshToken.equals(user.getRefreshToken())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Refresh token mismatch");
        }

        String newAccessToken  = jwtUtil.generateToken(username);
        String newRefreshToken = jwtUtil.generateRefreshToken(username);

        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);

        addCookie(response, "access_token",  newAccessToken,  24 * 60 * 60);
        addCookie(response, "refresh_token", newRefreshToken, 7 * 24 * 60 * 60);

        log.info("Tokens refreshed for: {}", username);
        return ResponseEntity.ok(new AuthResponse(newAccessToken, username, "Tokens refreshed"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Clears authentication cookies")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        clearCookie(response, "access_token");
        clearCookie(response, "refresh_token");
        log.info("User logged out");
        return ResponseEntity.ok("Logged out successfully");
    }

    // ---- helpers ----
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private void clearCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private String extractCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
