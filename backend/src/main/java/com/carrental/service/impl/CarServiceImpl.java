package com.carrental.service.impl;

import com.carrental.dto.request.CarRequest;
import com.carrental.dto.response.CarResponse;
import com.carrental.entity.Car;
import com.carrental.entity.CarStatus;
import com.carrental.exception.BusinessException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.CarRepository;
import com.carrental.service.CarService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;

    public CarServiceImpl(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "cars", key = "'all'")
    public List<CarResponse> getAllCars() {
        return carRepository.findAll().stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "cars", key = "'available'")
    public List<CarResponse> getAvailableCars() {
        return carRepository.findByDisponibleTrue().stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarResponse> searchCars(LocalDate startDate, LocalDate endDate,
                                        String type, Double minPrice, Double maxPrice) {
        List<Car> cars;

        if (startDate != null && endDate != null) {
            cars = carRepository.findAvailableCarsBetweenDates(startDate, endDate);
        } else {
            cars = carRepository.findByDisponibleTrue();
        }

        return cars.stream()
                .filter(car -> type == null || car.getType().equalsIgnoreCase(type))
                .filter(car -> minPrice == null || car.getPrixParJour().compareTo(BigDecimal.valueOf(minPrice)) >= 0)
                .filter(car -> maxPrice == null || car.getPrixParJour().compareTo(BigDecimal.valueOf(maxPrice)) <= 0)
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "cars", key = "#id")
    public CarResponse getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", id));
        return new CarResponse(car);
    }

    @Override
    @CacheEvict(value = "cars", allEntries = true)
    public CarResponse createCar(CarRequest request, MultipartFile imageFile) {
        if (carRepository.findByPlaque(request.getPlaque()).isPresent()) {
            throw new BusinessException("Une voiture avec cette plaque d'immatriculation existe déjà");
        }

        Car car = new Car();
        mapCarRequestToEntity(request, car);

        // Upload image si présente
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/cars/");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(filename);
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                car.setImageUrl("http://localhost:8080/uploads/cars/" + filename);
            } catch (IOException e) {
                throw new BusinessException("Erreur lors de l'enregistrement de l'image");
            }
        }

        car.setStatut(CarStatus.DISPONIBLE);
        car.setDisponible(true);

        Car savedCar = carRepository.save(car);
        return new CarResponse(savedCar);
    }

    @Override
    @CacheEvict(value = "cars", allEntries = true)
    public CarResponse updateCar(Long id, CarRequest request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", id));

        if (!car.getPlaque().equals(request.getPlaque())) {
            carRepository.findByPlaque(request.getPlaque())
                    .ifPresent(existingCar -> {
                        if (!existingCar.getId().equals(id)) {
                            throw new BusinessException("Une autre voiture avec cette plaque existe déjà");
                        }
                    });
        }

        mapCarRequestToEntity(request, car);
        Car updatedCar = carRepository.save(car);
        return new CarResponse(updatedCar);
    }

    @Override
    @CacheEvict(value = "cars", allEntries = true)
    public void deleteCar(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", id));

        boolean hasActiveReservations = car.getReservations().stream()
                .anyMatch(r -> r.getStatut() == com.carrental.entity.ReservationStatus.CONFIRMEE ||
                              r.getStatut() == com.carrental.entity.ReservationStatus.EN_ATTENTE);

        if (hasActiveReservations) {
            throw new BusinessException("Impossible de supprimer une voiture avec des réservations actives");
        }

        carRepository.delete(car);
    }

    @Override
    @CacheEvict(value = "cars", allEntries = true)
    public CarResponse updateCarStatus(Long id, String status) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", id));

        try {
            CarStatus carStatus = CarStatus.valueOf(status.toUpperCase());
            car.setStatut(carStatus);
            car.setDisponible(carStatus == CarStatus.DISPONIBLE);

            Car updatedCar = carRepository.save(car);
            return new CarResponse(updatedCar);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Statut invalide: " + status);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarResponse> getCarsByType(String type) {
        return carRepository.findByType(type).stream()
                .map(CarResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkCarAvailability(Long carId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("La date de début doit être avant la date de fin");
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Voiture", "id", carId));

        if (!car.isDisponible() || car.getStatut() != CarStatus.DISPONIBLE) {
            return false;
        }

        return car.getReservations().stream()
                .filter(r -> r.getStatut() != com.carrental.entity.ReservationStatus.ANNULEE &&
                             r.getStatut() != com.carrental.entity.ReservationStatus.TERMINEE)
                .noneMatch(r -> datesOverlap(r.getDateDebut(), r.getDateFin(), startDate, endDate));
    }

    private void mapCarRequestToEntity(CarRequest request, Car car) {
        car.setMarque(request.getMarque());
        car.setModele(request.getModele());
        car.setType(request.getType());
        car.setPlaque(request.getPlaque());
        car.setCouleur(request.getCouleur());
        car.setAnnee(request.getAnnee());
        car.setPrixParJour(request.getPrixParJour());
        // On ne remplace l'image que si request.imageUrl != null
        if(request.getImageUrl() != null) car.setImageUrl(request.getImageUrl());
        car.setDescription(request.getDescription());
        car.setOptions(request.getOptions());
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !(end1.isBefore(start2) || start1.isAfter(end2));
    }
}
