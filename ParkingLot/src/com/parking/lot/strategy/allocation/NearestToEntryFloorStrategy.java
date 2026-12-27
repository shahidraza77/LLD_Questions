package com.parking.lot.strategy.allocation;

import com.parking.lot.enums.SpotType;
import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.Vehicle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NearestToEntryFloorStrategy implements SpotAllocationStrategy {
    private final int entryFloor;
    private final boolean allowUpgrade;

    public NearestToEntryFloorStrategy(int entryFloor) {
        this(entryFloor, false);
    }

    public NearestToEntryFloorStrategy(int entryFloor, boolean allowUpgrade) {
        this.entryFloor = entryFloor;
        this.allowUpgrade = allowUpgrade;
    }

    @Override
    public ParkingSpot findAndReserve(Vehicle vehicle, List<ParkingFloor> floors) {
        List<SpotType> acceptableTypes = SpotCompatibility.compatibleSpots(vehicle.getVehicleType(), allowUpgrade);
        List<ParkingFloor> rankedFloors = new ArrayList<>(floors);
        rankedFloors.sort(
                Comparator.<ParkingFloor>comparingInt(f -> Math.abs(f.getFloorNumber() - entryFloor))
                        .thenComparingInt(ParkingFloor::getFloorNumber)
        );

        for (ParkingFloor floor : rankedFloors) {
            ParkingSpot spot = floor.reserveSpot(acceptableTypes, vehicle);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }
}
