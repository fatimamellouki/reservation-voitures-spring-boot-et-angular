package com.carrental.service;

import com.carrental.dto.response.AdminDashboardResponse;
import java.math.BigDecimal;
import java.util.Map;

public interface AdminService {
    AdminDashboardResponse getDashboardStats();
    Map<String, BigDecimal> getRevenueStatistics(String period);
    Map<String, Object> generateReservationReport(String startDate, String endDate);
    Map<String, Object> generatePaymentReport(String startDate, String endDate);
}