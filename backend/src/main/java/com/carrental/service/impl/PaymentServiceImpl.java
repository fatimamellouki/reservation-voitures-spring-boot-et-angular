package com.carrental.service.impl;

import com.carrental.dto.request.PaymentRequest;
import com.carrental.dto.response.PaymentResponse;
import com.carrental.entity.Payment;
import com.carrental.entity.PaymentStatus;
import com.carrental.entity.Reservation;
import com.carrental.entity.ReservationStatus;
import com.carrental.exception.BusinessException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.PaymentRepository;
import com.carrental.repository.ReservationRepository;
import com.carrental.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                             ReservationRepository reservationRepository) {
        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", id));
        return new PaymentResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", reservationId));
        
        Payment payment = paymentRepository.findByReservation(reservation)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement pour la réservation", "id", reservationId));
        
        return new PaymentResponse(payment);
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", request.getReservationId()));

        // Validate reservation status
        if (reservation.getStatut() != ReservationStatus.EN_ATTENTE) {
            throw new BusinessException("Cette réservation ne peut pas être payée");
        }

        // Check if payment already exists
        if (paymentRepository.existsByReservation(reservation)) {
            throw new BusinessException("Un paiement existe déjà pour cette réservation");
        }

        // Validate payment amount
        if (request.getMontant().compareTo(reservation.getMontantTotal()) != 0) {
            throw new BusinessException("Le montant du paiement (%s) ne correspond pas au montant de la réservation (%s)",
                    request.getMontant(), reservation.getMontantTotal());
        }

        // Generate transaction ID
        String transactionId = generateTransactionId();

        // Create payment
        Payment payment = new Payment();
        payment.setReservation(reservation);
        payment.setMontant(request.getMontant());
        payment.setModePaiement(request.getModePaiement());
        payment.setTransactionId(transactionId);
        payment.setDetails(buildPaymentDetails(request));

        // Process payment (simulate payment gateway)
        PaymentStatus paymentStatus = processWithPaymentGateway(request);
        payment.setStatut(paymentStatus);

        Payment savedPayment = paymentRepository.save(payment);

        // Update reservation status if payment successful
        if (paymentStatus == PaymentStatus.PAYE) {
            reservation.setStatut(ReservationStatus.CONFIRMEE);
            reservationRepository.save(reservation);
        }

        return new PaymentResponse(savedPayment);
    }

    @Override
    public PaymentResponse updatePaymentStatus(Long id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", id));

        payment.setStatut(status);
        
        // Update reservation status if payment is successful
        if (status == PaymentStatus.PAYE) {
            Reservation reservation = payment.getReservation();
            reservation.setStatut(ReservationStatus.CONFIRMEE);
            reservationRepository.save(reservation);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        return new PaymentResponse(updatedPayment);
    }

    @Override
    public PaymentResponse processRefund(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", id));

        if (payment.getStatut() != PaymentStatus.PAYE) {
            throw new BusinessException("Seuls les paiements payés peuvent être remboursés");
        }

        // Check if reservation can be refunded (within cancellation period)
        Reservation reservation = payment.getReservation();
        LocalDate today = LocalDate.now();
        
        if (today.isAfter(reservation.getDateDebut())) {
            throw new BusinessException("Les remboursements ne sont possibles qu'avant la date de début de réservation");
        }

        // Process refund (simulate)
        payment.setStatut(PaymentStatus.REMBOURSE);
        
        // Update reservation status
        reservation.setStatut(ReservationStatus.ANNULEE);
        reservationRepository.save(reservation);

        Payment updatedPayment = paymentRepository.save(payment);
        return new PaymentResponse(updatedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalRevenue() {
        BigDecimal revenue = paymentRepository.calculateTotalRevenue();
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyRevenue() {
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = LocalDate.now().atTime(23, 59, 59);
        
        BigDecimal revenue = paymentRepository.calculateRevenueBetweenDates(startOfMonth, endOfMonth);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatut(status).stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    // Helper methods
    private String generateTransactionId() {
        return "TXN_" + System.currentTimeMillis() + "_" + 
               java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String buildPaymentDetails(PaymentRequest request) {
        StringBuilder details = new StringBuilder();
        details.append("Mode de paiement: ").append(request.getModePaiement());
        
        if ("CARTE".equals(request.getModePaiement())) {
            if (request.getCarteNumero() != null) {
                String maskedCard = "**** **** **** " + 
                    request.getCarteNumero().substring(request.getCarteNumero().length() - 4);
                details.append(", Carte: ").append(maskedCard);
            }
            if (request.getCarteNom() != null) {
                details.append(", Nom: ").append(request.getCarteNom());
            }
        } else if ("PAYPAL".equals(request.getModePaiement())) {
            if (request.getPaypalEmail() != null) {
                details.append(", Email: ").append(request.getPaypalEmail());
            }
        }
        
        return details.toString();
    }

    private PaymentStatus processWithPaymentGateway(PaymentRequest request) {
        // Simulate payment processing
        // In a real application, integrate with Stripe, PayPal, etc.
        
        if ("CARTE".equals(request.getModePaiement())) {
            // Validate card details
            if (!isValidCardDetails(request)) {
                return PaymentStatus.ECHEC;
            }
        }
        
        // Simulate random failures for testing
        if (Math.random() < 0.05) { // 5% failure rate for testing
            return PaymentStatus.ECHEC;
        }
        
        return PaymentStatus.PAYE;
    }

    private boolean isValidCardDetails(PaymentRequest request) {
        if (request.getCarteNumero() == null || request.getCarteNumero().replaceAll("\\s+", "").length() != 16) {
            return false;
        }
        
        if (request.getCarteExpiration() == null || !request.getCarteExpiration().matches("\\d{2}/\\d{2}")) {
            return false;
        }
        
        if (request.getCarteCvv() == null || request.getCarteCvv().length() != 3) {
            return false;
        }
        
        return true;
    }
}