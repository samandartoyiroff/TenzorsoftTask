package uz.tuit.tenzorsoft.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
public class OrderItemResponseDto {

    private Long id;

    private Long orderId;

    private ProductResponseDto product;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;

}
