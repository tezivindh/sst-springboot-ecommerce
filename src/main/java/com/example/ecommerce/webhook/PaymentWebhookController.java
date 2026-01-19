package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/payment")
    public String handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        paymentService.updatePaymentStatus(request.getPaymentId(), request.getStatus());
        return "Webhook processed";
    }
}
