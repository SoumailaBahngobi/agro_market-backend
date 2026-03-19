package com.bios.agroMarket.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotEmpty private List<OrderItemRequest> items;
    private String deliveryAddress;
    private String notes;

    @Data
    public static class OrderItemRequest {
        @NotNull private Long productId;
        @Min(1)  private Integer quantity;
    }
}
