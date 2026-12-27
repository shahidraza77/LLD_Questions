package com.parking.lot.strategy.allocation;

import com.parking.lot.enums.SpotType;
import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.Vehicle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LowestFloorFirstStrategy implements SpotAllocationStrategy {
    private final boolean allowUpgrade;

    public LowestFloorFirstStrategy() {
        this(false);
    }

    public LowestFloorFirstStrategy(boolean allowUpgrade) {
        this.allowUpgrade = allowUpgrade;
    }

    @Override
    public ParkingSpot findAndReserve(Vehicle vehicle, List<ParkingFloor> floors) {
        List<SpotType> acceptableTypes = SpotCompatibility.compatibleSpots(vehicle.getVehicleType(), allowUpgrade);
        List<ParkingFloor> sortedFloors = new ArrayList<>(floors);
        sortedFloors.sort(Comparator.comparingInt(ParkingFloor::getFloorNumber));

        for (ParkingFloor floor : sortedFloors) {
            ParkingSpot spot = floor.reserveSpot(acceptableTypes, vehicle);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }
}
