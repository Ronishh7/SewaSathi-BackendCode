package com.sewasathi.project.controller;

import com.sewasathi.project.dto.CreatePaymentRequest;
import com.sewasathi.project.model.Payment;
import com.sewasathi.project.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<Payment> createPayment(@RequestBody CreatePaymentRequest request) {
        Payment payment = paymentService.createPayment(request.getBookingId(),
                request.getAmount(), request.getPaymentType(), request.getPaymentRefId());
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<String> refundPayment(@PathVariable Long id) {
        boolean refunded = paymentService.refundPayment(id);
        if (refunded) return ResponseEntity.ok("Payment refunded successfully");
        else return ResponseEntity.badRequest().body("Refund failed or payment not refundable");
    }
}