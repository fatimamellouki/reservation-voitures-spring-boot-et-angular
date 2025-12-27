package com.carrental.config;

import com.carrental.entity.*;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                     CarRepository carRepository,
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            // Create admin user if not exists
            if (userRepository.findByEmail("admin@carrental.com").isEmpty()) {
                User admin = new User();
                admin.setNom("Admin");
                admin.setPrenom("System");
                admin.setEmail("admin@carrental.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setTelephone("0600000000");
                admin.setAdresse("123 Rue Admin, Ville");
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);
                userRepository.save(admin);
                
                System.out.println("✅ Admin user created: admin@carrental.com / admin123");
            }

            // Create regular user if not exists
            if (userRepository.findByEmail("client@carrental.com").isEmpty()) {
                User client = new User();
                client.setNom("Client");
                client.setPrenom("Test");
                client.setEmail("client@carrental.com");
                client.setPassword(passwordEncoder.encode("client123"));
                client.setTelephone("0612345678");
                client.setAdresse("456 Rue Client, Ville");
                client.setRole(Role.USER);
                client.setEnabled(true);
                userRepository.save(client);
                
                System.out.println("✅ Client user created: client@carrental.com / client123");
            }

            // Create some demo cars if none exist
            if (carRepository.count() == 0) {
                // Car 1 - Berline
                Car car1 = new Car();
                car1.setMarque("Toyota");
                car1.setModele("Corolla");
                car1.setType("Berline");
                car1.setPlaque("AB-123-CD");
                car1.setCouleur("Blanc");
                car1.setAnnee(2022);
                car1.setPrixParJour(new BigDecimal("50.00"));
                car1.setStatut(CarStatus.DISPONIBLE);
                car1.setDisponible(true);
                car1.setImageUrl("https://example.com/toyota-corolla.jpg");
                car1.setDescription("Toyota Corolla 2022, économique, fiable et confortable. Parfaite pour les trajets urbains et les voyages.");
                car1.setOptions("{\"gps\": true, \"airbag\": true, \"climatisation\": true, \"bluetooth\": true}");
                carRepository.save(car1);

                // Car 2 - SUV
                Car car2 = new Car();
                car2.setMarque("BMW");
                car2.setModele("X5");
                car2.setType("SUV");
                car2.setPlaque("EF-456-GH");
                car2.setCouleur("Noir");
                car2.setAnnee(2023);
                car2.setPrixParJour(new BigDecimal("120.00"));
                car2.setStatut(CarStatus.DISPONIBLE);
                car2.setDisponible(true);
                car2.setImageUrl("https://example.com/bmw-x5.jpg");
                car2.setDescription("BMW X5 2023, luxe, performance et sécurité. Idéale pour les familles et les longs trajets.");
                car2.setOptions("{\"gps\": true, \"siegeEnfant\": true, \"toitOuvrant\": true, \"cuir\": true, \"caméraRecul\": true}");
                carRepository.save(car2);

                // Car 3 - Citadine
                Car car3 = new Car();
                car3.setMarque("Renault");
                car3.setModele("Clio");
                car3.setType("Citadine");
                car3.setPlaque("IJ-789-KL");
                car3.setCouleur("Rouge");
                car3.setAnnee(2021);
                car3.setPrixParJour(new BigDecimal("35.00"));
                car3.setStatut(CarStatus.DISPONIBLE);
                car3.setDisponible(true);
                car3.setImageUrl("https://example.com/renault-clio.jpg");
                car3.setDescription("Renault Clio 2021, économique et maniable. Parfaite pour la ville et les petits trajets.");
                car3.setOptions("{\"gps\": false, \"airbag\": true, \"radio\": true, \"climatisationManuelle\": true}");
                carRepository.save(car3);
                
                // Car 4 - Sport
                Car car4 = new Car();
                car4.setMarque("Porsche");
                car4.setModele("911");
                car4.setType("Sport");
                car4.setPlaque("MN-012-OP");
                car4.setCouleur("Jaune");
                car4.setAnnee(2023);
                car4.setPrixParJour(new BigDecimal("250.00"));
                car4.setStatut(CarStatus.DISPONIBLE);
                car4.setDisponible(true);
                car4.setImageUrl("https://example.com/porsche-911.jpg");
                car4.setDescription("Porsche 911 2023, performance exceptionnelle. Pour les occasions spéciales.");
                car4.setOptions("{\"gps\": true, \"cuir\": true, \"sport\": true, \"caméra360\": true}");
                carRepository.save(car4);
                
                // Car 5 - Utilitaire
                Car car5 = new Car();
                car5.setMarque("Volkswagen");
                car5.setModele("Transporter");
                car5.setType("Utilitaire");
                car5.setPlaque("QR-345-ST");
                car5.setCouleur("Gris");
                car5.setAnnee(2022);
                car5.setPrixParJour(new BigDecimal("80.00"));
                car5.setStatut(CarStatus.DISPONIBLE);
                car5.setDisponible(true);
                car5.setImageUrl("https://example.com/vw-transporter.jpg");
                car5.setDescription("Volkswagen Transporter 2022, spacieux et pratique. Idéal pour le transport de marchandises.");
                car5.setOptions("{\"gps\": true, \"airbag\": true, \"climatisation\": true, \"espace\": true}");
                carRepository.save(car5);
                
                System.out.println("✅ 5 demo cars created successfully");
            }
        };
    }
}