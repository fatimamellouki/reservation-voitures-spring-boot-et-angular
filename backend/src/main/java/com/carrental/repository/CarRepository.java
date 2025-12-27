package com.carrental.repository;

import com.carrental.entity.Car;
import com.carrental.entity.CarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;  
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    
    // Basic queries
    List<Car> findByType(String type);
    List<Car> findByDisponibleTrue();
    List<Car> findByStatut(CarStatus statut);
    Optional<Car> findByPlaque(String plaque);
    
    // Search queries
    List<Car> findByMarqueContainingIgnoreCase(String marque);
    List<Car> findByModeleContainingIgnoreCase(String modele);
    
    @Query("SELECT c FROM Car c WHERE c.disponible = true AND c.prixParJour BETWEEN :minPrice AND :maxPrice")
    List<Car> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                               @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT c FROM Car c WHERE LOWER(c.type) = LOWER(:type) AND c.disponible = true")
    List<Car> findAvailableByType(@Param("type") String type);
    
    // Availability check with date range
    @Query("SELECT c FROM Car c WHERE c.id NOT IN " +
           "(SELECT r.car.id FROM Reservation r WHERE " +
           "r.statut NOT IN ('ANNULEE', 'TERMINEE') AND " +
           "((:startDate BETWEEN r.dateDebut AND r.dateFin) OR " +
           "(:endDate BETWEEN r.dateDebut AND r.dateFin) OR " +
           "(r.dateDebut BETWEEN :startDate AND :endDate) OR " +
           "(r.dateFin BETWEEN :startDate AND :endDate))) " +
           "AND c.disponible = true AND c.statut = 'DISPONIBLE'")
    List<Car> findAvailableCarsBetweenDates(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
    
    // Count queries for dashboard
    @Query("SELECT COUNT(c) FROM Car c WHERE c.disponible = true")
    Long countAvailableCars();
    
    @Query("SELECT COUNT(c) FROM Car c WHERE c.statut = 'EN_MAINTENANCE'")
    Long countMaintenanceCars();
    
    @Query("SELECT c.type, COUNT(c) FROM Car c GROUP BY c.type")
    List<Object[]> countCarsByType();
}