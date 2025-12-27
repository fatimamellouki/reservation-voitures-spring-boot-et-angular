package com.carrental.repository;

import com.carrental.entity.Payment;
import com.carrental.entity.PaymentStatus;
import com.carrental.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    // Basic queries
    Optional<Payment> findByReservation(Reservation reservation);
    List<Payment> findByStatut(PaymentStatus status);
    List<Payment> findByModePaiement(String modePaiement);
    
    // Check if payment exists
    boolean existsByReservation(Reservation reservation);
    
    // Date-based queries
    List<Payment> findByDatePaiementBetween(LocalDateTime start, LocalDateTime end);
    
    // Transaction queries
    Optional<Payment> findByTransactionId(String transactionId);
    
    // Dashboard queries
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.statut = 'PAYE'")
    Long countSuccessfulPayments();
    
    @Query("SELECT SUM(p.montant) FROM Payment p WHERE p.statut = 'PAYE'")
    java.math.BigDecimal calculateTotalRevenue();
    
    @Query("SELECT SUM(p.montant) FROM Payment p WHERE p.statut = 'PAYE' AND " +
           "p.datePaiement BETWEEN :startDate AND :endDate")
    java.math.BigDecimal calculateRevenueBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.statut = 'PAYE' AND " +
           "p.datePaiement BETWEEN :startDate AND :endDate")
    Long countSuccessfulPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT p.modePaiement, COUNT(p), SUM(p.montant) FROM Payment p " +
           "WHERE p.statut = 'PAYE' GROUP BY p.modePaiement")
    List<Object[]> getPaymentStatsByMethod();
    
    @Query("SELECT p.statut, COUNT(p) FROM Payment p GROUP BY p.statut")
    List<Object[]> countPaymentsByStatus();
    
    // Monthly stats
    @Query("SELECT FUNCTION('MONTH', p.datePaiement), FUNCTION('YEAR', p.datePaiement), " +
           "COUNT(p), SUM(p.montant) FROM Payment p WHERE p.statut = 'PAYE' " +
           "GROUP BY FUNCTION('MONTH', p.datePaiement), FUNCTION('YEAR', p.datePaiement) " +
           "ORDER BY FUNCTION('YEAR', p.datePaiement) DESC, FUNCTION('MONTH', p.datePaiement) DESC")
    List<Object[]> getMonthlyPaymentStats();
}