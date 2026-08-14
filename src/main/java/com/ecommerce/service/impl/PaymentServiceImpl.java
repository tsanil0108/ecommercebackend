package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CreatePaymentRequest;
import com.ecommerce.dto.request.VerifyPaymentRequest;
import com.ecommerce.dto.response.PaymentResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.PaymentVerificationException;
import com.ecommerce.exception.ResourceAccessDeniedException;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    @Value("${razorpay.key-secret:}")
    private String razorpayKeySecret;

    @Override
    @Transactional
    public PaymentResponse createRazorpayOrder(Long userId, CreatePaymentRequest request) {
        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        // NOTE: integrate actual Razorpay SDK/HTTP call here to create the remote order
        // and store the returned razorpayOrderId. Placeholder id used below.
        String razorpayOrderId = "rzp_order_" + order.getOrderNumber();

        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(order.getPaymentMethod())
                .razorpayOrderId(razorpayOrderId)
                .amount(order.getGrandTotal())
                .currency("INR")
                .status(PaymentStatus.PENDING)
                .build();

        payment = paymentRepository.save(payment);
        return OrderMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse verifyPayment(Long userId, VerifyPaymentRequest request) {
        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found for this order"));

        if (!payment.getRazorpayOrderId().equals(request.getRazorpayOrderId())) {
            throw new ResourceAccessDeniedException("Razorpay order id mismatch");
        }

        boolean valid = verifySignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        if (!valid) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Signature verification failed");
            throw new PaymentVerificationException("Payment signature verification failed");
        }

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setStatus(PaymentStatus.PAID);

        order.setPaymentStatus(PaymentStatus.PAID);
        order.setStatus(OrderStatus.CONFIRMED);

        return OrderMapper.toPaymentResponse(payment);
    }

    /**
     * Verifies Razorpay's HMAC-SHA256 signature:
     * expected_signature = HMAC_SHA256(order_id + "|" + payment_id, key_secret)
     */
    private boolean verifySignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpayKeySecret.getBytes(), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes());

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }

            return MessageDigest.isEqual(hex.toString().getBytes(), signature.getBytes());
        } catch (Exception e) {
            throw new PaymentVerificationException("Unable to verify payment signature");
        }
    }
}