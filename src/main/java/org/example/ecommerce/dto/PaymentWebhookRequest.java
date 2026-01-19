package com.example.ecommerce.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentWebhookRequest {
    private String paymentId;
    private String orderId;
    private String status; // SUCCESS or FAILED
}
