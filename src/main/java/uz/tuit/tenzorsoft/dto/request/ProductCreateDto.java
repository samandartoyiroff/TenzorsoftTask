package uz.tuit.tenzorsoft.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import uz.tuit.tenzorsoft.annotations.NotZero;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductCreateDto {

    @NotBlank(message = "name cannot be blank")
    private String name;

    @NotNull
    @NotZero
    private BigDecimal price;

    @NotNull
    @NotZero
    private Integer stock;

    @NotNull
    private String category;


}
