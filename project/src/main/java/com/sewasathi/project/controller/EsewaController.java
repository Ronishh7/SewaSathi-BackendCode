package com.sewasathi.project.controller;

import com.sewasathi.project.dto.EsewaVerifyRequest;
import com.sewasathi.project.model.Payment;
import com.sewasathi.project.service.EsewaService;
import com.sewasathi.project.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/esewa")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EsewaController {

    private final EsewaService esewaService;
    private final PaymentService paymentService;

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody EsewaVerifyRequest request) {
        boolean verified = esewaService.verify(request.getRefId(), request.getAmount());
        if (verified) {
            Payment payment = paymentService.createPayment(request.getBookingId(),
                    request.getAmount(), "ESEWA", request.getRefId());
            payment.setStatus("SUCCESS");
            paymentService.markPaymentSuccess(payment.getId());
            return ResponseEntity.ok("Esewa payment verified successfully with Payment ID: " + payment.getId());
        } else {
            return ResponseEntity.badRequest().body("Esewa verification failed");
        }
    }

    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<String> refundPayment(@PathVariable Long paymentId) {
        boolean refunded = paymentService.refundPayment(paymentId);
        if (refunded) return ResponseEntity.ok("Esewa payment refunded successfully");
        else return ResponseEntity.badRequest().body("Esewa refund failed or not refundable");
    }
}