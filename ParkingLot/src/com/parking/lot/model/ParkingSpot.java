package com.parking.lot.model;

import com.parking.lot.enums.SpotType;
import java.util.Objects;

public class ParkingSpot {

    private final String id;
    private final SpotType spotType;
    private final int floorNumber;
    private Vehicle parkedVehicle; // null for free

    public ParkingSpot(String id, SpotType spotType, int floorNumber) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Spot id must not be blank");
        }
        this.id = id;
        this.spotType = Objects.requireNonNull(spotType, "spotType must not be null");
        this.floorNumber = floorNumber;
    }

    public boolean isFree() {
        return parkedVehicle == null;
    }

    public void park(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (!isFree()) {
            throw new IllegalStateException("Spot is already occupied: " + id);
        }
        this.parkedVehicle = vehicle;
    }

    public Vehicle unpark() {
        if (isFree()) {
            throw new IllegalStateException("Spot is already free: " + id);
        }
        Vehicle v = this.parkedVehicle;
        this.parkedVehicle = null;
        return v;
    }

    public String getId() {
        return id;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
}
