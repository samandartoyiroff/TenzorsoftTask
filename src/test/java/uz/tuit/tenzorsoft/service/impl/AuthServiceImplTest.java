package uz.tuit.tenzorsoft.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import uz.tuit.tenzorsoft.domain.User;
import uz.tuit.tenzorsoft.dto.request.LoginDto;
import uz.tuit.tenzorsoft.dto.response.TokenResponseDto;
import uz.tuit.tenzorsoft.exception.UserNotFoundException;
import uz.tuit.tenzorsoft.repository.UserRepository;
import uz.tuit.tenzorsoft.security.JwtUtil;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceImplTest {


    private AuthServiceImpl authService;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private UserRepository userRepository;

    @BeforeEach
    void before() {
        this.passwordEncoder = Mockito.mock(PasswordEncoder.class);
        this.jwtUtil = Mockito.mock(JwtUtil.class);
        this.userRepository = Mockito.mock(UserRepository.class);

        this.authService = new AuthServiceImpl(passwordEncoder, jwtUtil, userRepository);
    }

    @Test
    void loginSuccessfulTest() {
        LoginDto loginDto = new LoginDto("sam", "password123");
        User user = new User();
        user.setUsername("sam");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername("sam")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateAccessToken("sam")).thenReturn("mockToken");

        ResponseEntity<?> response = authService.login(loginDto);
        TokenResponseDto tokenResponse = (TokenResponseDto) response.getBody();

        System.out.println("Generated token: " + tokenResponse.getToken());

        assertEquals(200, response.getStatusCode().value());
        assertEquals("mockToken", tokenResponse.getToken());
    }

    @Test
    void loginUserNotFoundTest() {
        LoginDto loginDto = new LoginDto("sam", "password123");
        when(userRepository.findByUsername("sam")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> authService.login(loginDto));
    }

    @Test
    void loginIncorrectPasswordTest() {
        LoginDto loginDto = new LoginDto("sam", "wrongPassword");
        User user = new User();
        user.setUsername("sam");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername("sam")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(loginDto));
        assertEquals("Incorrect password", ex.getMessage());
    }







}
