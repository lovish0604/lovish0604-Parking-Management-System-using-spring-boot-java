package com.example.parking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="parking_transaction")
public class ParkingTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="vehicle_id")
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name="slot_id")
    private ParkingSlot slot;

    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Double amount;
    private boolean active = true;

    public ParkingTransaction() {}

    // Getters and Setters
    public Long getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public ParkingSlot getSlot() { return slot; }
    public void setSlot(ParkingSlot slot) { this.slot = slot; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
