package uz.tuit.tenzorsoft.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
public class OrderItemCreateDto {

    @NotNull
    private Long productId;

    @NotNull
    private Integer quantity;

    @NotNull
    private BigDecimal unitPrice;

    public OrderItemCreateDto(long id, int quantity, BigDecimal bigDecimal) {
        this.productId = id;
        this.quantity = quantity;
        this.unitPrice = bigDecimal;
    }
}
