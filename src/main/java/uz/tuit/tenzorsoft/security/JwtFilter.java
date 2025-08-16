package uz.tuit.tenzorsoft.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import uz.tuit.tenzorsoft.repository.UserRepository;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final UserRepository userRepository;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        String authorizationToken = request.getHeader("Authorization");

        if (authorizationToken == null || authorizationToken.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationToken.trim();

        try {
            if (!jwtUtil.isValid(token)) {
                System.err.println("Token yaroqsiz: " + token);
                return;
            }

            String username = jwtUtil.getUsername(token);
            userRepository.findByUsername(username).ifPresentOrElse(user -> {
                var auth = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getRoles()
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            }, () -> System.err.println("User topilmadi: " + username));

        } catch (Exception e) {
            System.err.println("JWT tokenni o‘qishda xatolik: " + e.getMessage());
        }

        filterChain.doFilter(request, response);


    }
}
