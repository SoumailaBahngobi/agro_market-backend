package com.bios.agroMarket.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PaymentVerifyRequest {
    @NotBlank private String transactionId;
    @NotNull  private Long orderId;
}
