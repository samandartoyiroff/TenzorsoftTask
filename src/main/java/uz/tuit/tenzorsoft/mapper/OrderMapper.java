package uz.tuit.tenzorsoft.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uz.tuit.tenzorsoft.domain.Order;
import uz.tuit.tenzorsoft.domain.OrderItem;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.response.OrderItemResponseDto;
import uz.tuit.tenzorsoft.dto.response.OrderResponseDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {


    @Mapping(source = "id", target = "id")
    @Mapping(source = "customerName", target = "customerName")
    @Mapping(source = "customerEmail", target = "customerEmail")
    @Mapping(source = "orderDate", target = "orderDate")
    @Mapping(source = "status", target = "orderStatus")
    @Mapping(source = "totalAmount", target = "totalAmount")
    @Mapping(source = "orderItems", target = "orderItems")
    OrderResponseDto toDto(Order order);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "order.id", target = "orderId")
    @Mapping(source = "product", target = "product")
    @Mapping(source = "quantity", target = "quantity")
    @Mapping(source = "unitPrice", target = "unitPrice")
    @Mapping(source = "totalPrice", target = "totalPrice")
    OrderItemResponseDto toDto(OrderItem orderItem);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "stock", target = "stock")
    @Mapping(source = "category", target = "category")
    @Mapping(source = "isActive", target = "isActive")
    @Mapping(source = "createdAt", target = "createdAt")
    ProductResponseDto toDto(Product product);

    List<OrderResponseDto> toListDto(List<Order> orders);
}
