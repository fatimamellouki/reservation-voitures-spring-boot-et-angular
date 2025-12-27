package com.carrental.service.impl;

import com.carrental.dto.response.AdminDashboardResponse;
import com.carrental.entity.CarStatus;
import com.carrental.entity.PaymentStatus;
import com.carrental.entity.ReservationStatus;
import com.carrental.repository.CarRepository;
import com.carrental.repository.PaymentRepository;
import com.carrental.repository.ReservationRepository;
import com.carrental.repository.UserRepository;
import com.carrental.service.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;

    public AdminServiceImpl(CarRepository carRepository,
                           UserRepository userRepository,
                           ReservationRepository reservationRepository,
                           PaymentRepository paymentRepository) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public AdminDashboardResponse getDashboardStats() {
        AdminDashboardResponse response = new AdminDashboardResponse();
        
        // Total counts
        response.setTotalCars(carRepository.count());
        response.setTotalUsers(userRepository.count());
        response.setTotalReservations(reservationRepository.count());
        
        // Active reservations (confirmed and ongoing)
        response.setActiveReservations(reservationRepository.countActiveReservations());
        
        // Revenue statistics
        BigDecimal totalRevenue = paymentRepository.calculateTotalRevenue();
        response.setRevenueTotal(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = LocalDate.now().atTime(23, 59, 59);
        BigDecimal monthlyRevenue = paymentRepository.calculateRevenueBetweenDates(startOfMonth, endOfMonth);
        response.setRevenueMensuel(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
        
        // Cars by type
        List<Object[]> carsByTypeData = carRepository.countCarsByType();
        Map<String, Long> carsByType = carsByTypeData.stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
        response.setCarsByType(carsByType);
        
        // Reservations by status
        List<Object[]> reservationsByStatusData = reservationRepository.countReservationsByStatus();
        Map<String, Long> reservationsByStatus = reservationsByStatusData.stream()
                .collect(Collectors.toMap(
                        obj -> ((ReservationStatus) obj[0]).name(),
                        obj -> (Long) obj[1]
                ));
        response.setReservationsByStatus(reservationsByStatus);
        
        // Revenue by month (last 6 months)
        Map<String, BigDecimal> revenueByMonth = getRevenueStatistics("monthly");
        response.setRevenueByMonth(revenueByMonth);
        
        // Available and maintenance cars
        response.setAvailableCars(carRepository.countAvailableCars());
        response.setMaintenanceCars(carRepository.countMaintenanceCars());
        
        return response;
    }

    @Override
    public Map<String, BigDecimal> getRevenueStatistics(String period) {
        Map<String, BigDecimal> revenueStats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        
        if ("monthly".equals(period)) {
            // Last 6 months revenue
            for (int i = 5; i >= 0; i--) {
                YearMonth yearMonth = YearMonth.now().minusMonths(i);
                LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
                LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);
                
                BigDecimal monthlyRevenue = paymentRepository.calculateRevenueBetweenDates(start, end);
                revenueStats.put(yearMonth.format(DateTimeFormatter.ofPattern("MMM yyyy")), 
                               monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
            }
        } else if ("weekly".equals(period)) {
            // Last 4 weeks revenue
            for (int i = 3; i >= 0; i--) {
                LocalDate weekStart = LocalDate.now().minusWeeks(i).with(java.time.DayOfWeek.MONDAY);
                LocalDate weekEnd = weekStart.plusDays(6);
                
                BigDecimal weeklyRevenue = paymentRepository.calculateRevenueBetweenDates(
                    weekStart.atStartOfDay(), 
                    weekEnd.atTime(23, 59, 59)
                );
                revenueStats.put("Semaine " + (4 - i), 
                               weeklyRevenue != null ? weeklyRevenue : BigDecimal.ZERO);
            }
        } else {
            // Daily revenue for last 7 days
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                BigDecimal dailyRevenue = paymentRepository.calculateRevenueBetweenDates(
                    date.atStartOfDay(),
                    date.atTime(23, 59, 59)
                );
                revenueStats.put(date.format(DateTimeFormatter.ofPattern("dd/MM")), 
                               dailyRevenue != null ? dailyRevenue : BigDecimal.ZERO);
            }
        }
        
        return revenueStats;
    }

    @Override
    public Map<String, Object> generateReservationReport(String startDate, String endDate) {
        Map<String, Object> report = new HashMap<>();
        
        LocalDateTime start = startDate != null ? 
            LocalDate.parse(startDate).atStartOfDay() : 
            LocalDate.now().minusMonths(1).atStartOfDay();
        LocalDateTime end = endDate != null ? 
            LocalDate.parse(endDate).atTime(23, 59, 59) : 
            LocalDate.now().atTime(23, 59, 59);
        
        // Get reservations in date range
        List<com.carrental.entity.Reservation> reservations = 
            reservationRepository.findByDateReservationBetween(start, end);
        
        report.put("period", start.toLocalDate() + " - " + end.toLocalDate());
        report.put("totalReservations", reservations.size());
        
        // Calculate total revenue from confirmed reservations
        BigDecimal totalRevenue = reservations.stream()
                .filter(r -> r.getStatut() == ReservationStatus.CONFIRMEE)
                .map(com.carrental.entity.Reservation::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("totalRevenue", totalRevenue);
        
        // Group by status
        Map<String, Long> reservationsByStatus = reservations.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getStatut().name(),
                        Collectors.counting()
                ));
        report.put("reservationsByStatus", reservationsByStatus);
        
        // Group by car type
        Map<String, Long> reservationsByCarType = reservations.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCar().getType(),
                        Collectors.counting()
                ));
        report.put("reservationsByCarType", reservationsByCarType);
        
        // Average duration
        double avgDuration = reservations.stream()
                .mapToLong(r -> java.time.temporal.ChronoUnit.DAYS.between(
                    r.getDateDebut(), r.getDateFin()))
                .average()
                .orElse(0.0);
        report.put("averageDurationDays", String.format("%.1f", avgDuration));
        
        return report;
    }

    @Override
    public Map<String, Object> generatePaymentReport(String startDate, String endDate) {
        Map<String, Object> report = new HashMap<>();
        
        LocalDateTime start = startDate != null ? 
            LocalDate.parse(startDate).atStartOfDay() : 
            LocalDate.now().minusMonths(1).atStartOfDay();
        LocalDateTime end = endDate != null ? 
            LocalDate.parse(endDate).atTime(23, 59, 59) : 
            LocalDate.now().atTime(23, 59, 59);
        
        // Get payments in date range
        List<com.carrental.entity.Payment> payments = 
            paymentRepository.findByDatePaiementBetween(start, end);
        
        report.put("period", start.toLocalDate() + " - " + end.toLocalDate());
        report.put("totalPayments", payments.size());
        
        // Calculate total successful revenue
        BigDecimal totalRevenue = payments.stream()
                .filter(p -> p.getStatut() == PaymentStatus.PAYE)
                .map(com.carrental.entity.Payment::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("totalRevenue", totalRevenue);
        
        // Group by payment method
        Map<String, Long> paymentsByMethod = payments.stream()
                .collect(Collectors.groupingBy(
                        com.carrental.entity.Payment::getModePaiement,
                        Collectors.counting()
                ));
        report.put("paymentsByMethod", paymentsByMethod);
        
        // Group by status
        Map<String, Long> paymentsByStatus = payments.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatut().name(),
                        Collectors.counting()
                ));
        report.put("paymentsByStatus", paymentsByStatus);
        
        // Success rate
        long successfulPayments = payments.stream()
                .filter(p -> p.getStatut() == PaymentStatus.PAYE)
                .count();
        double successRate = payments.size() > 0 ? 
            (double) successfulPayments / payments.size() * 100 : 0.0;
        report.put("successRate", String.format("%.2f%%", successRate));
        
        // Average payment amount
        double avgAmount = payments.stream()
                .mapToDouble(p -> p.getMontant().doubleValue())
                .average()
                .orElse(0.0);
        report.put("averageAmount", String.format("%.2f", avgAmount));
        
        return report;
    }
}