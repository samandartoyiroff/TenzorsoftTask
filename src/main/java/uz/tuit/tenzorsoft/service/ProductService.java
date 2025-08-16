package uz.tuit.tenzorsoft.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;

public interface ProductService {
    ResponseEntity<?> saveProduct(@Valid ProductCreateDto productCreateDto);

    ResponseEntity<?> updateProduct(Long id, @Valid ProductUpdateDto productUpdateDto);

    ResponseEntity<?> findAll(int page, int size);

    ResponseEntity<?> findById(Long id);

    ResponseEntity<?> delete(Long id);

    ResponseEntity<?> search(String name, String category);

}
