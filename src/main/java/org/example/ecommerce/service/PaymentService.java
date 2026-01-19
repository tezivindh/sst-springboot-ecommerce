package com.example.ecommerce.service;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public Payment createPayment(Order order) {
        Payment payment = Payment.builder()
                .orderId(order.getId())
                .amount(order.getTotalAmount())
                .status("PENDING")
                .paymentId("pay_mock_" + System.currentTimeMillis())
                .createdAt(Instant.now())
                .build();

        paymentRepository.save(payment);

        // Mock webhook: after 3 seconds, automatically mark SUCCESS
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                updatePaymentStatus(payment.getPaymentId(), "SUCCESS");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();

        return payment;
    }

    public void updatePaymentStatus(String paymentId, String status) {
        Payment payment = paymentRepository.findByPaymentId(paymentId);
        if (payment != null) {
            payment.setStatus(status);
            paymentRepository.save(payment);

            // Update order status
            Order order = orderRepository.findById(payment.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            order.setStatus(status.equals("SUCCESS") ? "PAID" : "FAILED");
            orderRepository.save(order);
        }
    }
}
