package com.carrental.service;

import com.carrental.dto.request.CarRequest;
import com.carrental.dto.response.CarResponse;
import java.time.LocalDate;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface CarService {
    List<CarResponse> getAllCars();
    List<CarResponse> getAvailableCars();
    List<CarResponse> searchCars(LocalDate startDate, LocalDate endDate, String type, Double minPrice, Double maxPrice);
    CarResponse getCarById(Long id);
    CarResponse updateCar(Long id, CarRequest request);
    void deleteCar(Long id);
    CarResponse updateCarStatus(Long id, String status);
    List<CarResponse> getCarsByType(String type);
    CarResponse createCar(CarRequest request, MultipartFile imageFile);
    boolean checkCarAvailability(Long carId, LocalDate startDate, LocalDate endDate);
}