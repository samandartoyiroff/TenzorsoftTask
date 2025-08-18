package uz.tuit.tenzorsoft.service;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;

import java.util.List;

public interface ProductService {
    ProductResponseDto saveProduct(@Valid ProductCreateDto productCreateDto);

    ProductResponseDto updateProduct(Long id, @Valid ProductUpdateDto productUpdateDto);

    Page<ProductResponseDto> findAll(int page, int size);

    ProductResponseDto findById(Long id);

    ProductResponseDto delete(Long id);

    List<ProductResponseDto> search(String name, String category);

}
