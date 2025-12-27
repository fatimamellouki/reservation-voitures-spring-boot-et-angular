package com.carrental.service;

import com.carrental.dto.request.ReservationRequest;
import com.carrental.dto.response.ReservationResponse;
import com.carrental.entity.ReservationStatus;
import java.util.List;

public interface ReservationService {
    List<ReservationResponse> getAllReservations();
    List<ReservationResponse> getReservationsByUser(Long userId);
    List<ReservationResponse> getReservationsByCar(Long carId);
    ReservationResponse getReservationById(Long id);
    ReservationResponse createReservation(ReservationRequest request);
    ReservationResponse updateReservationStatus(Long id, ReservationStatus status);
    ReservationResponse cancelReservation(Long id);
    void deleteReservation(Long id);
    List<String> getAvailableDates(Long carId);
    boolean isCarAvailable(Long carId, String startDate, String endDate);
    List<ReservationResponse> getReservationsByStatus(ReservationStatus status);
}