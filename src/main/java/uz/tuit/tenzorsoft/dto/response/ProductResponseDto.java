package uz.tuit.tenzorsoft.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@ToString
public class ProductResponseDto {

    private Long id;

    private String name;

    private BigDecimal price;

    private Integer stock;

    private String category;

    private Boolean isActive;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime createdAt;

}
