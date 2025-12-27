package com.carrental.service;

import com.carrental.dto.request.PaymentRequest;
import com.carrental.dto.response.PaymentResponse;
import com.carrental.entity.PaymentStatus;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    List<PaymentResponse> getAllPayments();
    PaymentResponse getPaymentById(Long id);
    PaymentResponse getPaymentByReservation(Long reservationId);
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse updatePaymentStatus(Long id, PaymentStatus status);
    PaymentResponse processRefund(Long id);
    BigDecimal calculateTotalRevenue();
    BigDecimal calculateMonthlyRevenue();
    List<PaymentResponse> getPaymentsByStatus(PaymentStatus status);
}