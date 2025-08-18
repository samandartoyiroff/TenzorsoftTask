package uz.tuit.tenzorsoft.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.model.OrderStatus;
import uz.tuit.tenzorsoft.service.OrderService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/order")
@Tag(name = "Order Management", description = "APIs for managing customer orders")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Create a new order", description = "Creates a new order with the provided order items and customer details.")
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody @Valid OrderCreateDto orderCreateDto) {
        return ResponseEntity.ok(orderService.createOrder(orderCreateDto));
    }

    @Operation(summary = "Get all orders", description = "Fetches a list of all customer orders.")
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderService.findAllOrders());
    }

    @Operation(summary = "Get order by ID", description = "Fetches order details by order ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @Operation(summary = "Delete order by ID", description = "Cancels and deletes an order by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrderById(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    @Operation(summary = "Change order status", description = "Updates the status of an order (e.g., PENDING, CONFIRMED, SHIPPED).")
    @PutMapping("/{id}/{status}")
    public ResponseEntity<?> changeStatus(
            @PathVariable(name = "id") Long id,
            @PathVariable(name = "status") OrderStatus status
    ){
        return ResponseEntity.ok(orderService.changeStatus(id, status));
    }

    @Operation(summary = "Get orders by email", description = "Fetches all orders placed by a specific customer using their email.")
    @GetMapping("/user/{email}")
    public ResponseEntity<?> getOrdersByEmail(@PathVariable(name = "email") String email) {
        return ResponseEntity.ok(orderService.getUserOrders(email));
    }

}
