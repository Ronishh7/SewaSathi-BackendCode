package com.sewasathi.project.controller;

import com.sewasathi.project.dto.KhaltiVerifyRequest;
import com.sewasathi.project.model.Payment;
import com.sewasathi.project.service.KhaltiService;
import com.sewasathi.project.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/khalti")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KhaltiController {

    private final KhaltiService khaltiService;
    private final PaymentService paymentService;

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody KhaltiVerifyRequest request) {
        boolean verified = khaltiService.verify(request.getToken(), request.getAmount());
        if (verified) {
            Payment payment = paymentService.createPayment(request.getBookingId(),
                    request.getAmount(), "KHALTI", request.getToken());
            payment.setStatus("SUCCESS");
            paymentService.markPaymentSuccess(payment.getId());
            return ResponseEntity.ok("Khalti payment verified successfully with Payment ID: " + payment.getId());
        } else {
            return ResponseEntity.badRequest().body("Khalti verification failed");
        }
    }

    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<String> refundPayment(@PathVariable Long paymentId) {
        boolean refunded = paymentService.refundPayment(paymentId);
        if (refunded) return ResponseEntity.ok("Khalti payment refunded successfully");
        else return ResponseEntity.badRequest().body("Khalti refund failed or not refundable");
    }
}