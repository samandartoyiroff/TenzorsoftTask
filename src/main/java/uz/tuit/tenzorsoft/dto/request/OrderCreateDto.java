package uz.tuit.tenzorsoft.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import uz.tuit.tenzorsoft.annotations.ValidEmail;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@ToString
public class OrderCreateDto {

    @NotNull
    private String customerName;

    @ValidEmail
    private String customerEmail;

    @NotNull
    private BigDecimal totalAmount;

    @NotNull
    private List<OrderItemCreateDto> listOrderItem;

}
