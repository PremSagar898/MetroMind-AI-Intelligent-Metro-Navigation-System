package com.metromind;

import com.metromind.dto.request.RegisterRequest;
import com.metromind.dto.response.AuthResponse;
import com.metromind.exception.DuplicateEmailException;
import com.metromind.model.User;
import com.metromind.repository.UserRepository;
import com.metromind.security.JwtUtil;
import com.metromind.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @Mock AuthenticationManager authenticationManager;
    @InjectMocks AuthService authService;

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Prem"); req.setEmail("prem@test.com");
        req.setPassword("Test@1234"); req.setPhone("9876543210");

        when(userRepository.existsByEmail("prem@test.com")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(userRepository.save(any())).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(1L); return u;
        });
        when(jwtUtil.generateAccessToken(any())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any())).thenReturn("refresh_token");

        AuthResponse res = authService.register(req);
        assertEquals("prem@test.com", res.getEmail());
        assertEquals("USER", res.getRole());
        assertNotNull(res.getAccessToken());
    }

    @Test
    void register_duplicateEmail_throws() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("dup@test.com");
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () -> authService.register(req));
    }
}
