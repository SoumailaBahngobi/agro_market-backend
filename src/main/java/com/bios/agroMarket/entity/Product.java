package com.bios.agroMarket.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "products")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(nullable = false, length = 150) private String name;
    @Column(columnDefinition = "TEXT") private String description;
    @NotNull @DecimalMin("0.0") @Column(nullable = false, precision = 12, scale = 2) private BigDecimal price;
    @Min(0) @Column(nullable = false) @Builder.Default private Integer stock = 0;
    @Column(nullable = false, length = 20) @Builder.Default private String unit = "kg";
    @NotBlank @Column(nullable = false, length = 30) private String category;
    @Column(name = "image_url", length = 500) private String imageUrl;
    @Column(nullable = false) @Builder.Default private boolean available = true;
    @Column(name = "created_at", nullable = false, updatable = false) @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at") @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }
}
