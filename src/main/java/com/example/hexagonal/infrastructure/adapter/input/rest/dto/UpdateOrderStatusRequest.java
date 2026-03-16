package com.example.hexagonal.infrastructure.adapter.input.rest.dto;

import com.example.hexagonal.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
    @NotNull OrderStatus status
) {}
