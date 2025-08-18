package uz.tuit.tenzorsoft.mapper;

import org.mapstruct.Mapper;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {


    ProductResponseDto toDto(Product product);

    List<ProductResponseDto> toDtoList(List<Product> products);

}
