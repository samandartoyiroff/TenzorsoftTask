package uz.tuit.tenzorsoft.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.dto.request.OrderItemCreateDto;
import uz.tuit.tenzorsoft.dto.response.OrderItemResponseDto;
import uz.tuit.tenzorsoft.dto.response.OrderResponseDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;
import uz.tuit.tenzorsoft.model.OrderStatus;
import uz.tuit.tenzorsoft.security.JwtUtil;
import uz.tuit.tenzorsoft.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private OrderCreateDto orderCreateDto;
    private OrderResponseDto orderResponse;

    @BeforeEach
    void setUp() {
        OrderItemCreateDto item1 = new OrderItemCreateDto(1L, 2, new BigDecimal("50.00"));
        OrderItemCreateDto item2 = new OrderItemCreateDto(2L, 1, new BigDecimal("30.00"));

        orderCreateDto = new OrderCreateDto();
        orderCreateDto.setCustomerName("Samandar Toyirov");
        orderCreateDto.setCustomerEmail("samandar@gmail.com");
        orderCreateDto.setListOrderItem(List.of(item1, item2));



        ProductResponseDto product1 = new ProductResponseDto();
        product1.setId(1L);
        product1.setName("Product A");
        product1.setCategory("Category 1");
        product1.setPrice(new BigDecimal("50.00"));

        ProductResponseDto product2 = new ProductResponseDto();
        product2.setId(2L);
        product2.setName("Product B");
        product2.setCategory("Category 2");
        product2.setPrice(new BigDecimal("30.00"));

        OrderItemResponseDto itemResp1 = new OrderItemResponseDto();
        itemResp1.setId(1L);
        itemResp1.setOrderId(1001L);
        itemResp1.setProduct(product1);
        itemResp1.setQuantity(2);
        itemResp1.setUnitPrice(product1.getPrice());
        itemResp1.setTotalPrice(product1.getPrice().multiply(BigDecimal.valueOf(item1.getQuantity())));

        OrderItemResponseDto itemResp2 = new OrderItemResponseDto();
        itemResp2.setId(2L);
        itemResp2.setOrderId(1001L);
        itemResp2.setProduct(product2);
        itemResp2.setQuantity(1);
        itemResp2.setUnitPrice(product2.getPrice());
        itemResp2.setTotalPrice(product2.getPrice().multiply(BigDecimal.valueOf(item2.getQuantity())));

        BigDecimal calculatedTotalAmount = itemResp1.getTotalPrice().add(itemResp2.getTotalPrice());

        // Buyurtma javobi (OrderResponseDto)
        orderResponse = new OrderResponseDto();
        orderResponse.setId("1001");
        orderResponse.setCustomerName("Samandar Toyirov");
        orderResponse.setCustomerEmail("samandar@gmail.com");
        orderResponse.setOrderDate(LocalDateTime.now());
        orderResponse.setOrderStatus(OrderStatus.PENDING);
        orderResponse.setTotalAmount(calculatedTotalAmount);
        orderResponse.setOrderItems(List.of(itemResp1, itemResp2));
    }

    @Test
    void createOrder() throws Exception {
        when(orderService.createOrder(any(OrderCreateDto.class)))
                .thenReturn(orderResponse);

        mockMvc.perform(post("/api/v1/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderCreateDto)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderResponse.getId()))
                .andExpect(jsonPath("$.customerName").value(orderResponse.getCustomerName()))
                .andExpect(jsonPath("$.orderItems[0].quantity").value(2))
                .andExpect(jsonPath("$.orderItems[1].quantity").value(1));
    }

    @Test
    void getAllOrders() throws Exception {
        when(orderService.findAllOrders())
                .thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/v1/order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderResponse.getId()))
                .andExpect(jsonPath("$[0].orderItems").isArray());
    }

    @Test
    void getOrderById() throws Exception {
        when(orderService.findById(any(Long.class)))
                .thenReturn(orderResponse);

        mockMvc.perform(get("/api/v1/order/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderResponse.getId()))
                .andExpect(jsonPath("$.customerEmail").value(orderResponse.getCustomerEmail()));
    }

    @Test
    void deleteOrderById() throws Exception {
        when(orderService.cancelOrder(any(Long.class)))
                .thenReturn(orderResponse);

        mockMvc.perform(delete("/api/v1/order/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderResponse.getId()))
                .andExpect(jsonPath("$.orderStatus").value(OrderStatus.PENDING.toString()));
    }

    @Test
    void changeStatus() throws Exception {
        orderResponse.setOrderStatus(OrderStatus.CONFIRMED);
        when(orderService.changeStatus(any(Long.class), any(OrderStatus.class)))
                .thenReturn(orderResponse);

        mockMvc.perform(put("/api/v1/order/{id}/{status}", 1L, OrderStatus.CONFIRMED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value(OrderStatus.CONFIRMED.toString()))
                .andExpect(jsonPath("$.id").value(orderResponse.getId()));
    }

    @Test
    void getOrdersByEmail() throws Exception {
        when(orderService.getUserOrders(any(String.class)))
                .thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/v1/order/user/{email}", "samandar@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerEmail").value(orderResponse.getCustomerEmail()))
                .andExpect(jsonPath("$[0].orderItems").isArray());
    }
}