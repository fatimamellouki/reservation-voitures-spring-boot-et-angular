package com.carrental.dto.response;

import java.math.BigDecimal;
import java.util.Map;

public class AdminDashboardResponse {
    private Long totalCars;
    private Long totalUsers;
    private Long totalReservations;
    private Long activeReservations;
    private BigDecimal revenueTotal;
    private BigDecimal revenueMensuel;
    private Map<String, Long> carsByType;
    private Map<String, Long> reservationsByStatus;
    private Map<String, BigDecimal> revenueByMonth;
    private Long availableCars;
    private Long maintenanceCars;

    // Getters and Setters
    public Long getTotalCars() { return totalCars; }
    public void setTotalCars(Long totalCars) { this.totalCars = totalCars; }

    public Long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }

    public Long getTotalReservations() { return totalReservations; }
    public void setTotalReservations(Long totalReservations) { this.totalReservations = totalReservations; }

    public Long getActiveReservations() { return activeReservations; }
    public void setActiveReservations(Long activeReservations) { this.activeReservations = activeReservations; }

    public BigDecimal getRevenueTotal() { return revenueTotal; }
    public void setRevenueTotal(BigDecimal revenueTotal) { this.revenueTotal = revenueTotal; }

    public BigDecimal getRevenueMensuel() { return revenueMensuel; }
    public void setRevenueMensuel(BigDecimal revenueMensuel) { this.revenueMensuel = revenueMensuel; }

    public Map<String, Long> getCarsByType() { return carsByType; }
    public void setCarsByType(Map<String, Long> carsByType) { this.carsByType = carsByType; }

    public Map<String, Long> getReservationsByStatus() { return reservationsByStatus; }
    public void setReservationsByStatus(Map<String, Long> reservationsByStatus) { this.reservationsByStatus = reservationsByStatus; }

    public Map<String, BigDecimal> getRevenueByMonth() { return revenueByMonth; }
    public void setRevenueByMonth(Map<String, BigDecimal> revenueByMonth) { this.revenueByMonth = revenueByMonth; }

    public Long getAvailableCars() { return availableCars; }
    public void setAvailableCars(Long availableCars) { this.availableCars = availableCars; }

    public Long getMaintenanceCars() { return maintenanceCars; }
    public void setMaintenanceCars(Long maintenanceCars) { this.maintenanceCars = maintenanceCars; }
}