package com.example.hexagonal.infrastructure.adapter.input.rest;

import com.example.hexagonal.application.port.input.CreateOrderUseCase;
import com.example.hexagonal.application.port.input.GetOrderUseCase;
import com.example.hexagonal.application.port.input.ListOrdersUseCase;
import com.example.hexagonal.application.port.input.UpdateOrderStatusUseCase;
import com.example.hexagonal.infrastructure.adapter.input.rest.dto.CreateOrderRequest;
import com.example.hexagonal.infrastructure.adapter.input.rest.dto.OrderResponse;
import com.example.hexagonal.infrastructure.adapter.input.rest.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Input adapter (driving adapter): translates HTTP requests into use case calls.
 * Depends only on input port interfaces, never on the service implementation.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;

    public OrderRestController(
        CreateOrderUseCase createOrderUseCase,
        GetOrderUseCase getOrderUseCase,
        ListOrdersUseCase listOrdersUseCase,
        UpdateOrderStatusUseCase updateOrderStatusUseCase
    ) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.listOrdersUseCase = listOrdersUseCase;
        this.updateOrderStatusUseCase = updateOrderStatusUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        var command = new CreateOrderUseCase.CreateOrderCommand(
            request.customerId(),
            request.items().stream()
                .map(i -> new CreateOrderUseCase.OrderItemCommand(
                    i.productId(), i.productName(), i.quantity(), i.unitPrice(), i.currency()
                ))
                .toList()
        );
        return OrderResponse.from(createOrderUseCase.createOrder(command));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable String orderId) {
        return OrderResponse.from(getOrderUseCase.getOrder(orderId));
    }

    @GetMapping
    public List<OrderResponse> listOrders(@RequestParam String customerId) {
        return listOrdersUseCase.listOrdersByCustomer(customerId).stream()
            .map(OrderResponse::from)
            .toList();
    }

    @PatchMapping("/{orderId}/status")
    public OrderResponse updateStatus(
        @PathVariable String orderId,
        @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return OrderResponse.from(updateOrderStatusUseCase.updateStatus(orderId, request.status()));
    }
}
