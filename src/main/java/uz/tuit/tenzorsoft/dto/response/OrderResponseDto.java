package uz.tuit.tenzorsoft.dto.response;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import uz.tuit.tenzorsoft.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {

    private String id;

    private String customerName;

    private String customerEmail;

    @JsonFormat(pattern = "dd/MM/yyyy HH:ss")
    private LocalDateTime orderDate;

    private OrderStatus orderStatus;

    private BigDecimal totalAmount;

    private List<OrderItemResponseDto> orderItems;

    public OrderResponseDto(String id) {
        this.id = id;
    }
}
