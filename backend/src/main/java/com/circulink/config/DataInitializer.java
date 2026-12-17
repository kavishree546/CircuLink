package com.circulink.config;

import com.circulink.enums.MaterialCategory;
import com.circulink.enums.RequestStatus;
import com.circulink.model.*;
import com.circulink.repository.MaterialRepository;
import com.circulink.repository.PickupRepository;
import com.circulink.repository.UserRepository;
import com.circulink.repository.WalletRepository;
import com.circulink.strategy.BalancedPriorityStrategy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Seeds default recyclable materials and demo accounts on first startup
 * if the tables are empty.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedInitialData(MaterialRepository materialRepository,
                                             UserRepository userRepository,
                                             WalletRepository walletRepository,
                                             PickupRepository pickupRepository,
                                             PasswordEncoder passwordEncoder,
                                             BalancedPriorityStrategy priorityStrategy) {
        return args -> {
            for (MaterialCategory category : MaterialCategory.values()) {
                materialRepository.findByCategory(category).orElseGet(() ->
                        materialRepository.save(new Material(
                                category.getDefaultName(),
                                category,
                                category.getDefaultPricePerKg(),
                                category.getDefaultCo2FactorPerKg(),
                                "Standard recyclable " + category.getDefaultName().toLowerCase()
                        ))
                );
            }

            if (userRepository.count() == 0) {
                String demoHash = passwordEncoder.encode("Demo@123");

                HouseholdUser ananya = userRepository.save(new HouseholdUser(
                        "ananya_home", "ananya@circulink.local", demoHash,
                        "9876543210", "South Zone", "42 Green Park Avenue"));
                HouseholdUser rohan = userRepository.save(new HouseholdUser(
                        "rohan_home", "rohan@circulink.local", demoHash,
                        "9876543211", "Central", "18 Lake View Road"));
                CollectorUser karthik = userRepository.save(new CollectorUser(
                        "karthik_collector", "karthik@circulink.local", demoHash,
                        "9123456780", "South Zone", "Hub 3, Industrial Estate", "TN-09-CL-4421"));
                CollectorUser meera = userRepository.save(new CollectorUser(
                        "meera_collector", "meera@circulink.local", demoHash,
                        "9123456781", "Central", "Hub 1, City Center", "TN-01-CL-7788"));

                walletRepository.save(new Wallet(ananya));
                walletRepository.save(new Wallet(rohan));
                walletRepository.save(new Wallet(karthik));
                walletRepository.save(new Wallet(meera));

                Material plastic = materialRepository.findByCategory(MaterialCategory.PLASTIC).orElseThrow();
                Material ewaste = materialRepository.findByCategory(MaterialCategory.E_WASTE).orElseThrow();
                Material metal = materialRepository.findByCategory(MaterialCategory.METAL).orElseThrow();

                PickupRequest req1 = PickupRequest.builder()
                        .household(ananya)
                        .material(ewaste)
                        .estimatedWeightKg(new BigDecimal("4.50"))
                        .estimatedValue(ewaste.calculateValue(new BigDecimal("4.50")))
                        .location("42 Green Park Avenue")
                        .zone("South Zone")
                        .notes("Old router, keyboard, and 2 power adapters")
                        .urgencyLevel(4)
                        .build();
                req1.setCreatedAt(LocalDateTime.now().minusHours(12));
                req1.setPriorityScore(priorityStrategy.calculateScore(req1, "South Zone"));
                pickupRepository.save(req1);

                PickupRequest req2 = PickupRequest.builder()
                        .household(rohan)
                        .material(plastic)
                        .estimatedWeightKg(new BigDecimal("10.00"))
                        .estimatedValue(plastic.calculateValue(new BigDecimal("10.00")))
                        .location("18 Lake View Road")
                        .zone("Central")
                        .notes("Sorted PET bottles in 2 bags")
                        .urgencyLevel(2)
                        .build();
                req2.setCreatedAt(LocalDateTime.now().minusHours(4));
                req2.setPriorityScore(priorityStrategy.calculateScore(req2, "Central"));
                pickupRepository.save(req2);

                PickupRequest req3 = PickupRequest.builder()
                        .household(ananya)
                        .material(metal)
                        .estimatedWeightKg(new BigDecimal("6.00"))
                        .estimatedValue(metal.calculateValue(new BigDecimal("6.00")))
                        .location("42 Green Park Avenue")
                        .zone("South Zone")
                        .notes("Aluminum cans and copper wire bundle")
                        .urgencyLevel(3)
                        .build();
                req3.setStatus(RequestStatus.PENDING);
                req3.setCreatedAt(LocalDateTime.now().minusHours(26));
                req3.setPriorityScore(priorityStrategy.calculateScore(req3, "South Zone"));
                pickupRepository.save(req3);
            }
        };
    }
}
