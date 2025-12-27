package com.carrental.repository;

import com.carrental.entity.Car;
import com.carrental.entity.Reservation;
import com.carrental.entity.ReservationStatus;
import com.carrental.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Basic queries
    List<Reservation> findByUser(User user);
    List<Reservation> findByCar(Car car);
    List<Reservation> findByStatut(ReservationStatus status);
    
    // Date-based queries
    List<Reservation> findByDateDebutBetween(LocalDate start, LocalDate end);
    List<Reservation> findByDateFinBetween(LocalDate start, LocalDate end);
    List<Reservation> findByDateReservationBetween(LocalDateTime start, LocalDateTime end);
    
    // Overlapping reservations check
    @Query("SELECT r FROM Reservation r WHERE r.car.id = :carId AND " +
           "r.statut NOT IN ('ANNULEE', 'TERMINEE') AND " +
           "((:startDate BETWEEN r.dateDebut AND r.dateFin) OR " +
           "(:endDate BETWEEN r.dateDebut AND r.dateFin) OR " +
           "(r.dateDebut BETWEEN :startDate AND :endDate) OR " +
           "(r.dateFin BETWEEN :startDate AND :endDate))")
    List<Reservation> findOverlappingReservations(@Param("carId") Long carId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
    
    // Dashboard queries
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.statut = 'CONFIRMEE' AND " +
           "CURRENT_DATE BETWEEN r.dateDebut AND r.dateFin")
    Long countActiveReservations();
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.statut = 'CONFIRMEE'")
    Long countConfirmedReservations();
    
    @Query("SELECT r.statut, COUNT(r) FROM Reservation r GROUP BY r.statut")
    List<Object[]> countReservationsByStatus();
    
    @Query("SELECT MONTH(r.dateReservation), YEAR(r.dateReservation), COUNT(r), SUM(r.montantTotal) " +
           "FROM Reservation r WHERE r.statut = 'CONFIRMEE' " +
           "GROUP BY MONTH(r.dateReservation), YEAR(r.dateReservation) " +
           "ORDER BY YEAR(r.dateReservation) DESC, MONTH(r.dateReservation) DESC")
    List<Object[]> getMonthlyReservationStats();
    
    // Revenue queries
    @Query("SELECT SUM(r.montantTotal) FROM Reservation r WHERE r.statut = 'CONFIRMEE'")
    java.math.BigDecimal getTotalRevenue();
    
    @Query("SELECT SUM(r.montantTotal) FROM Reservation r WHERE r.statut = 'CONFIRMEE' AND " +
           "r.dateReservation BETWEEN :startDate AND :endDate")
    java.math.BigDecimal getRevenueBetweenDates(@Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);
}