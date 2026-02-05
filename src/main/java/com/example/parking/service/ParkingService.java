package com.example.parking.service;

import com.example.parking.model.*;
import com.example.parking.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ParkingService {
    private final ParkingSlotRepository slotRepo;
    private final VehicleRepository vehicleRepo;
    private final TransactionRepository txRepo;
    private final double RATE_PER_HOUR = 20.0;

    public ParkingService(ParkingSlotRepository slotRepo, VehicleRepository vehicleRepo, TransactionRepository txRepo) {
        this.slotRepo = slotRepo;
        this.vehicleRepo = vehicleRepo;
        this.txRepo = txRepo;
    }

    @Transactional
    public String parkVehicle(String plate, String type) {
        
        var existingTxOpt = txRepo.findByVehicle_PlateNumberAndActiveTrue(plate);
        if (existingTxOpt.isPresent()) {
            return "ALREADY_PARKED|Slot:" + existingTxOpt.get().getSlot().getSlotNumber();
        }

        var slotOpt = slotRepo.findFirstByOccupiedFalse();
        if (slotOpt.isEmpty()) return "PARKING_FULL";

        var slot = slotOpt.get();
        slot.setOccupied(true);
        slotRepo.save(slot);

        // Fetch vehicle or create new
        var vehicle = vehicleRepo.findByPlateNumber(plate).orElseGet(() -> {
            var v = new Vehicle();
            v.setPlateNumber(plate);
            return vehicleRepo.save(v);
        });

        vehicle.setVehicleType(type);
        vehicleRepo.save(vehicle);

        var tx = new ParkingTransaction();
        tx.setVehicle(vehicle);
        tx.setSlot(slot);
        tx.setEntryTime(LocalDateTime.now());
        tx.setActive(true);
        txRepo.save(tx);

        return "PARKED|Slot:" + slot.getSlotNumber();
    }

    @Transactional
    public String exitVehicle(String plate) {
        var txOpt = txRepo.findByVehicle_PlateNumberAndActiveTrue(plate);
        if (txOpt.isEmpty()) return "NO_ACTIVE_SESSION";

        var tx = txOpt.get();
        tx.setExitTime(LocalDateTime.now());

        long minutes = Duration.between(tx.getEntryTime(), tx.getExitTime()).toMinutes();
        double amount = minutes * 2; // 1 min = 2 Rs
        tx.setAmount(amount + 10);

        tx.setActive(false);
        txRepo.save(tx);

        var slot = tx.getSlot();
        slot.setOccupied(false);
        slotRepo.save(slot);

        return String.format("EXITED|AMOUNT:%.2f|MINUTES:%d|Slot:%s", tx.getAmount(), minutes, slot.getSlotNumber());
    }

    public List<Map<String, String>> getCurrentStatus() {
        List<ParkingTransaction> activeTx = txRepo.findAllByActiveTrue();
        List<Map<String, String>> list = new ArrayList<>();

        for(ParkingTransaction tx : activeTx) {
            Map<String, String> map = new HashMap<>();
            map.put("plate", tx.getVehicle().getPlateNumber());
            map.put("slot", tx.getSlot().getSlotNumber());
            map.put("type", tx.getVehicle().getType()); 
            map.put("entryTime", tx.getEntryTime().toString());
            list.add(map);
        }

        return list;
    }
}
