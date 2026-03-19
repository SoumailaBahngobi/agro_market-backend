package com.bios.agroMarket.controller;

import com.bios.agroMarket.dto.request.CreateOrderRequest;
import com.bios.agroMarket.entity.Order;
import com.bios.agroMarket.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> create(@Valid @RequestBody CreateOrderRequest req, Principal principal) {
        return ResponseEntity.ok(orderService.create(req, principal.getName()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<Order>> myOrders(Principal principal) {
        return ResponseEntity.ok(orderService.getByUser(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }
}
