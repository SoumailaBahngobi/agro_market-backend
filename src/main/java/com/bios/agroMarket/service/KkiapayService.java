package com.bios.agroMarket.service;

import com.bios.agroMarket.entity.Order;
import com.bios.agroMarket.entity.Payment;
import com.bios.agroMarket.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KkiapayService {

    private static final Logger log = LoggerFactory.getLogger(KkiapayService.class);

    @Value("${kkiapay.private-key}")
    private String privateKey;

    @Value("${kkiapay.verify-url}")
    private String verifyUrl;

    private final PaymentRepository paymentRepository;

    @SuppressWarnings("unchecked")
    public Map<String, Object> verifyTransaction(String transactionId) {
        if (paymentRepository.existsByTransactionId(transactionId)) {
            throw new RuntimeException("Transaction déjà traitée : " + transactionId);
        }

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-private-key", privateKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        log.info("Vérification KKiaPay — transactionId: {}", transactionId);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    verifyUrl + transactionId + "/status",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );
            return response.getBody();
        } catch (Exception e) {
            log.error("Erreur KKiaPay API : {}", e.getMessage());
            throw new RuntimeException("Erreur KKiaPay : " + e.getMessage());
        }
    }

    public Payment savePayment(Order order, String transactionId,
                               String status, Map<String, Object> kkiapayResponse) {
        // Convertit la Map en JSON string sans ObjectMapper
        String jsonResponse = mapToJson(kkiapayResponse);

        Payment payment = Payment.builder()
                .order(order)
                .transactionId(transactionId)
                .status(status)
                .amount(order.getTotalAmount())
                .paymentMethod("MOBILE_MONEY")
                .kkiapayResponse(jsonResponse)
                .build();

        return paymentRepository.save(payment);
    }

    /**
     * Convertit une Map<String, Object> en JSON string
     * sans dépendance externe — uniquement avec l'API Java standard
     */
    private String mapToJson(Map<String, Object> map) {
        if (map == null) return "{}";

        String entries = map.entrySet().stream()
                .map(e -> {
                    String key   = "\"" + escapeJson(String.valueOf(e.getKey())) + "\"";
                    String value = toJsonValue(e.getValue());
                    return key + ": " + value;
                })
                .collect(Collectors.joining(", "));

        return "{" + entries + "}";
    }

    private String toJsonValue(Object value) {
        if (value == null)              return "null";
        if (value instanceof Boolean)   return value.toString();
        if (value instanceof Number)    return value.toString();
        if (value instanceof Map<?,?> m) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nested = (Map<String, Object>) m;
            return mapToJson(nested);
        }
        return "\"" + escapeJson(String.valueOf(value)) + "\"";
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}