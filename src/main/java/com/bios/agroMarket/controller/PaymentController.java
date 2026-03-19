package com.bios.agroMarket.controller;

import com.bios.agroMarket.dto.request.PaymentVerifyRequest;
import com.bios.agroMarket.entity.Order;
import com.bios.agroMarket.service.KkiapayService;
import com.bios.agroMarket.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor @Slf4j
public class PaymentController {
    private final KkiapayService kkiapayService;
    private final OrderService orderService;

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@Valid @RequestBody PaymentVerifyRequest req) {
        Map<String, Object> tx = kkiapayService.verifyTransaction(req.getTransactionId());
        String status = (String) tx.get("status");
        if ("SUCCESS".equalsIgnoreCase(status)) {
            Order order = orderService.markAsPaid(req.getOrderId(), req.getTransactionId());
            kkiapayService.savePayment(order, req.getTransactionId(), "SUCCESS", tx);
            log.info("Paiement confirmé — orderId: {}, txId: {}", req.getOrderId(), req.getTransactionId());
            return ResponseEntity.ok(Map.of("success", true,
                "message", "Paiement confirmé", "orderId", order.getId()));
        }
        return ResponseEntity.status(402).body(Map.of("success", false,
            "message", "Paiement non confirmé", "status", status));
    }
}
