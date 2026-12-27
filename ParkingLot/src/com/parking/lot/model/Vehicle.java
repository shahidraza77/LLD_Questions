package com.parking.lot.model;

import com.parking.lot.enums.VehicleType;
import java.util.Objects;

public class Vehicle {
    private final String plate;
    private final VehicleType vehicleType;

    public Vehicle(String plate, VehicleType vehicleType) {
        if (plate == null || plate.isBlank()) {
            throw new IllegalArgumentException("Vehicle plate must not be blank");
        }
        this.plate = plate;
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType must not be null");
    }

    public String getPlate() {
        return plate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}
