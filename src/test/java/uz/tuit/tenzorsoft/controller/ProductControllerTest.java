package uz.tuit.tenzorsoft.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;
import uz.tuit.tenzorsoft.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper; // For JSON serialization

    @Test
    void addProduct() throws Exception {
        // Arrange
        ProductCreateDto createDto = new ProductCreateDto(
                "Olma", BigDecimal.TEN, 23, "Meva"
        ); // Populate fields as needed
        ProductResponseDto responseDto = new ProductResponseDto(); // Populate fields as needed
        when(productService.saveProduct(any(ProductCreateDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(post("/api/v1/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk());
    }

    @Test
    void updateProduct() throws Exception {
        // Arrange
        Long id = 1L;
        ProductUpdateDto updateDto = new ProductUpdateDto(
                "Olma", BigDecimal.TEN, 23, "Meva"
        ); // Populate fields
        ProductResponseDto responseDto = new ProductResponseDto(); // Populate fields
        when(productService.updateProduct(eq(id), any(ProductUpdateDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(put("/api/v1/product/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk());// Adjust based on fields
    }

    @Test
    void getProduct() throws Exception {
        // Arrange
        List<ProductResponseDto> products = List.of(new ProductResponseDto()); // Populate as needed
        when(productService.findAll(0, 10)).thenReturn(
                Page.empty()
        );

        // Act & Assert
        mockMvc.perform(get("/api/v1/product")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void getProductById() throws Exception {
        // Arrange
        Long id = 1L;
        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);
        when(productService.findById(id)).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(get("/api/v1/product/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id)); // Adjust based on fields
    }

    @Test
    void deleteProduct() throws Exception {
        // Arrange
        Long id = 1L;
        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);// Populate as needed
        when(productService.delete(id)).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/product/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id)); // Adjust based on fields
    }

    @Test
    void searchProduct() throws Exception {
        // Arrange
        String name = "test";
        String category = "category";
        List<ProductResponseDto> products = List.of(new ProductResponseDto()); // Populate as needed
        when(productService.search(name, category)).thenReturn(products);

        // Act & Assert
        mockMvc.perform(get("/api/v1/product/search")
                        .param("name", name)
                        .param("category", category))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}