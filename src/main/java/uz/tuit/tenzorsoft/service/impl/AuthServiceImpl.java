package uz.tuit.tenzorsoft.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uz.tuit.tenzorsoft.domain.User;
import uz.tuit.tenzorsoft.dto.request.LoginDto;
import uz.tuit.tenzorsoft.dto.response.TokenResponseDto;
import uz.tuit.tenzorsoft.exception.UserNotFoundException;
import uz.tuit.tenzorsoft.repository.UserRepository;
import uz.tuit.tenzorsoft.security.JwtUtil;
import uz.tuit.tenzorsoft.service.AuthService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    public ResponseEntity<?> login(LoginDto loginDto) {
        log.info("Login attempt for username: {}", loginDto.getUsername());

        try {
            User user = userRepository.findByUsername(loginDto.getUsername())
                    .orElseThrow(() -> {
                        log.warn("User not found with username: {}", loginDto.getUsername());
                        return new UserNotFoundException("User not found");
                    });

            if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                log.warn("Incorrect password attempt for username: {}", loginDto.getUsername());
                throw new RuntimeException("Incorrect password");
            }

            var auth = new UsernamePasswordAuthenticationToken(user.getUsername(), null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);

            String token = jwtUtil.generateAccessToken(loginDto.getUsername());
            log.info("User {} logged in successfully", loginDto.getUsername());

            return ResponseEntity.ok(new TokenResponseDto(token));
        } catch (Exception e) {
            log.error("Login failed for username {}: {}", loginDto.getUsername(), e.getMessage());
            throw e;
        }
    }
}
