package com.bios.agroMarket.service;

import com.bios.agroMarket.dto.request.CreateOrderRequest;
import com.bios.agroMarket.entity.*;
import com.bios.agroMarket.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order create(CreateOrderRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        Order order = Order.builder().user(user)
            .deliveryAddress(req.getDeliveryAddress()).notes(req.getNotes()).build();
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var itemReq : req.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + itemReq.getProductId()));
            if (!product.isAvailable() || product.getStock() < itemReq.getQuantity())
                throw new RuntimeException("Stock insuffisant pour : " + product.getName());
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            items.add(OrderItem.builder().order(order).product(product)
                .quantity(itemReq.getQuantity()).unitPrice(product.getPrice()).subtotal(subtotal).build());
            total = total.add(subtotal);
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);
        }
        order.setItems(items); order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional
    public Order markAsPaid(Long orderId, String transactionId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Commande introuvable : " + orderId));
        order.setStatus(Order.Status.PAID);
        return orderRepository.save(order);
    }

    public List<Order> getByUser(String email) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(email);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Commande introuvable : " + id));
    }

    public Page<Order> getAll(int page, int size) {
        return orderRepository.findAllByOrderByCreatedAtDesc(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    @Transactional
    public Order updateStatus(Long id, String status) {
        Order order = getById(id);
        order.setStatus(Order.Status.valueOf(status.toUpperCase()));
        return orderRepository.save(order);
    }

    public Map<String, Object> getStats() {
        return Map.of("total", orderRepository.count(),
            "pending",   orderRepository.countByStatus(Order.Status.PENDING),
            "paid",      orderRepository.countByStatus(Order.Status.PAID),
            "shipped",   orderRepository.countByStatus(Order.Status.SHIPPED),
            "delivered", orderRepository.countByStatus(Order.Status.DELIVERED),
            "revenue",   orderRepository.sumPaidOrders());
    }
}
