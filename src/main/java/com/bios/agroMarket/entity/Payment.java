package com.bios.agroMarket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false) private Order order;
    @Column(name = "transaction_id", nullable = false, unique = true, length = 100) private String transactionId;
    @Column(nullable = false, length = 20) private String status;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal amount;
    @Column(name = "payment_method", length = 50) private String paymentMethod;
    @Column(name = "kkiapay_response", columnDefinition = "TEXT") private String kkiapayResponse;
    @Column(name = "created_at", nullable = false, updatable = false) @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
