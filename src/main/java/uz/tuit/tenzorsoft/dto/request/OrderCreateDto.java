package uz.tuit.tenzorsoft.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import uz.tuit.tenzorsoft.annotations.ValidEmail;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreateDto {

    @NotNull
    private String customerName;

    @ValidEmail
    private String customerEmail;

    @NotNull
    private List<OrderItemCreateDto> listOrderItem;


}

