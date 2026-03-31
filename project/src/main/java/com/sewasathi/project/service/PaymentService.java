package com.sewasathi.project.service;

import com.sewasathi.project.model.Booking;
import com.sewasathi.project.model.Payment;
import com.sewasathi.project.repository.BookingRepository;
import com.sewasathi.project.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final EsewaService esewaService;
    private final KhaltiService khaltiService;

    // Create payment
    public Payment createPayment(Long bookingId, Double amount, String paymentType, String paymentRefId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Payment payment = Payment.builder()
                .booking(booking)
                .amount(amount)
                .paymentType(paymentType)
                .paymentRefId(paymentRefId)
                .status("PENDING")
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Check for extra payment
        if (amount > booking.getAmount()) {
            double extra = amount - booking.getAmount();
            refundExtra(savedPayment, extra);
        }

        return savedPayment;
    }

    // Refund extra payment
    private void refundExtra(Payment payment, double extraAmount) {
        boolean refundSuccess = false;

        if (payment.getPaymentType().equalsIgnoreCase("ESEWA")) {
            refundSuccess = esewaService.refund(payment.getPaymentRefId(), extraAmount);
        } else if (payment.getPaymentType().equalsIgnoreCase("KHALTI")) {
            refundSuccess = khaltiService.refund(payment.getPaymentRefId(), extraAmount);
        }

        if (refundSuccess) {
            System.out.println("Extra amount refunded: " + extraAmount + " for paymentId: " + payment.getId());
        } else {
            System.out.println("Extra amount refund failed for paymentId: " + payment.getId());
        }
    }

    // Verify payment and mark SUCCESS
    public Payment markPaymentSuccess(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus("SUCCESS");
        return paymentRepository.save(payment);
    }

    // Refund full payment
    public boolean refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.getStatus().equals("SUCCESS")) return false;

        boolean refunded = false;
        if (payment.getPaymentType().equalsIgnoreCase("ESEWA")) {
            refunded = esewaService.refund(payment.getPaymentRefId(), payment.getAmount());
        } else if (payment.getPaymentType().equalsIgnoreCase("KHALTI")) {
            refunded = khaltiService.refund(payment.getPaymentRefId(), payment.getAmount());
        }

        if (refunded) {
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
        }

        return refunded;
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}