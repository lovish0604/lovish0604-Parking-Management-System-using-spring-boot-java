package com.example.parking.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.parking.model.ParkingTransaction;

public interface TransactionRepository extends JpaRepository<ParkingTransaction, Long> {
    Optional<ParkingTransaction> findByVehicle_PlateNumberAndActiveTrue(String plateNumber);
    List<ParkingTransaction> findAllByActiveTrue(); 
}
