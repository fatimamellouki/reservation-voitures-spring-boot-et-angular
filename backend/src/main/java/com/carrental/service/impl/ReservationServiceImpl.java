package com.carrental.service.impl;

import com.carrental.dto.request.ReservationRequest;
import com.carrental.dto.response.ReservationResponse;
import com.carrental.entity.Car;
import com.carrental.entity.CarStatus;
import com.carrental.entity.Reservation;
import com.carrental.entity.ReservationStatus;
import com.carrental.entity.User;
import com.carrental.exception.BusinessException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.CarRepository;
import com.carrental.repository.ReservationRepository;
import com.carrental.repository.UserRepository;
import com.carrental.service.ReservationService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                 UserRepository userRepository,
                                 CarRepository carRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", userId));
        
        return reservationRepository.findByUser(user).stream()
                .map(ReservationResponse::new)
                .sorted((r1, r2) -> r2.getDateReservation().compareTo(r1.getDateReservation()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByCar(Long carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", carId));
        
        return reservationRepository.findByCar(car).stream()
                .map(ReservationResponse::new)
                .sorted((r1, r2) -> r2.getDateReservation().compareTo(r1.getDateReservation()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));
        return new ReservationResponse(reservation);
    }

    @Override
    public ReservationResponse createReservation(ReservationRequest request) {
        // Validate dates
        validateReservationDates(request.getDateDebut(), request.getDateFin());

        // Get car and user
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", request.getCarId()));
        
        // Get current authenticated user
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", currentUsername));

        // Check car availability
        if (!isCarAvailableForDates(car, request.getDateDebut(), request.getDateFin())) {
            throw new BusinessException("La voiture '%s %s' n'est pas disponible pour ces dates",
                    car.getMarque(), car.getModele());
        }

        // Calculate total amount
        BigDecimal totalAmount = calculateReservationPrice(car, request.getDateDebut(), request.getDateFin());

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setUser(currentUser);
        reservation.setCar(car);
        reservation.setDateDebut(request.getDateDebut());
        reservation.setDateFin(request.getDateFin());
        reservation.setMontantTotal(totalAmount);
        reservation.setNotes(request.getNotes());
        reservation.setStatut(ReservationStatus.EN_ATTENTE);

        // Update car status if reservation is confirmed immediately
        // (for now, wait for payment to confirm)
        car.setDisponible(false);
        carRepository.save(car);

        Reservation savedReservation = reservationRepository.save(reservation);
        return new ReservationResponse(savedReservation);
    }

    @Override
    public ReservationResponse updateReservationStatus(Long id, ReservationStatus status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        reservation.setStatut(status);
        
        // Update car availability based on reservation status
        Car car = reservation.getCar();
        if (status == ReservationStatus.ANNULEE || status == ReservationStatus.TERMINEE) {
            car.setStatut(CarStatus.DISPONIBLE);
            car.setDisponible(true);
            carRepository.save(car);
        } else if (status == ReservationStatus.CONFIRMEE) {
            car.setDisponible(false);
            carRepository.save(car);
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return new ReservationResponse(updatedReservation);
    }

    @Override
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Check if reservation can be cancelled
        if (reservation.getStatut() != ReservationStatus.EN_ATTENTE && 
            reservation.getStatut() != ReservationStatus.CONFIRMEE) {
            throw new BusinessException("Cette réservation ne peut pas être annulée");
        }

        // Check cancellation policy (at least 24 hours before start)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cancellationDeadline = reservation.getDateDebut().atStartOfDay().minusHours(24);
        
        if (now.isAfter(cancellationDeadline)) {
            throw new BusinessException("Les réservations doivent être annulées au moins 24 heures avant la date de début");
        }

        reservation.setStatut(ReservationStatus.ANNULEE);
        
        // Update car status
        Car car = reservation.getCar();
        car.setStatut(CarStatus.DISPONIBLE);
        car.setDisponible(true);
        carRepository.save(car);

        Reservation updatedReservation = reservationRepository.save(reservation);
        return new ReservationResponse(updatedReservation);
    }

    @Override
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Only allow deletion of cancelled or completed reservations
        if (reservation.getStatut() != ReservationStatus.ANNULEE && 
            reservation.getStatut() != ReservationStatus.TERMINEE) {
            throw new BusinessException("Impossible de supprimer une réservation active");
        }

        reservationRepository.delete(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableDates(Long carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", carId));
        
        List<String> availableDates = new ArrayList<>();
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(3); // Show availability for next 3 months
        
        for (LocalDate date = startDate; date.isBefore(endDate); date = date.plusDays(1)) {
            if (isCarAvailableForDates(car, date, date)) {
                availableDates.add(date.toString());
            }
        }
        
        return availableDates;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isCarAvailable(Long carId, String startDateStr, String endDateStr) {
        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);
        
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", carId));
        
        return isCarAvailableForDates(car, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatut(status).stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    // Helper methods
    private void validateReservationDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("La date de début doit être avant la date de fin");
        }
        
        if (startDate.isBefore(LocalDate.now())) {
            throw new BusinessException("La date de début doit être dans le futur");
        }
        
        // Maximum rental period: 30 days
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        if (daysBetween > 30) {
            throw new BusinessException("La durée maximale de location est de 30 jours");
        }
    }

    private boolean isCarAvailableForDates(Car car, LocalDate startDate, LocalDate endDate) {
        if (!car.isDisponible() || car.getStatut() != CarStatus.DISPONIBLE) {
            return false;
        }

        // Check for overlapping reservations
        List<Reservation> overlappingReservations = reservationRepository
                .findOverlappingReservations(car.getId(), startDate, endDate);
        
        return overlappingReservations.isEmpty();
    }

    private BigDecimal calculateReservationPrice(Car car, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days == 0) days = 1; // Minimum 1 day
        
        // Apply discounts for longer rentals
        BigDecimal dailyRate = car.getPrixParJour();
        BigDecimal total = dailyRate.multiply(BigDecimal.valueOf(days));
        
        // 10% discount for rentals longer than 7 days
        if (days > 7) {
            total = total.multiply(BigDecimal.valueOf(0.9));
        }
        // 15% discount for rentals longer than 14 days
        else if (days > 14) {
            total = total.multiply(BigDecimal.valueOf(0.85));
        }
        // 20% discount for rentals longer than 21 days
        else if (days > 21) {
            total = total.multiply(BigDecimal.valueOf(0.8));
        }
        
        return total.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}