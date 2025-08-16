package uz.tuit.tenzorsoft.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import uz.tuit.tenzorsoft.dto.request.LoginDto;

public interface AuthService {
    ResponseEntity<?> login(@Valid LoginDto loginDto);
}
