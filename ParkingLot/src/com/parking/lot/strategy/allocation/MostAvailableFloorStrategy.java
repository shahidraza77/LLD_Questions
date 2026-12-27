package com.parking.lot.strategy.allocation;

import com.parking.lot.enums.SpotType;
import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.Vehicle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MostAvailableFloorStrategy implements SpotAllocationStrategy {
    private final boolean allowUpgrade;

    public MostAvailableFloorStrategy() {
        this(false);
    }

    public MostAvailableFloorStrategy(boolean allowUpgrade) {
        this.allowUpgrade = allowUpgrade;
    }

    private static final class FloorAvailability {
        private final ParkingFloor floor;
        private final int availableCount;

        private FloorAvailability(ParkingFloor floor, int availableCount) {
            this.floor = floor;
            this.availableCount = availableCount;
        }
    }

    @Override
    public ParkingSpot findAndReserve(Vehicle vehicle, List<ParkingFloor> floors) {
        List<SpotType> acceptableTypes = SpotCompatibility.compatibleSpots(vehicle.getVehicleType(), allowUpgrade);

        List<FloorAvailability> rankedFloors = new ArrayList<>(floors.size());
        for (ParkingFloor floor : floors) {
            rankedFloors.add(new FloorAvailability(floor, floor.getAvailableCount(acceptableTypes)));
        }
        rankedFloors.sort(
                Comparator.comparingInt((FloorAvailability fa) -> fa.availableCount)
                        .reversed()
                        .thenComparingInt(fa -> fa.floor.getFloorNumber())
        );

        for (FloorAvailability candidate : rankedFloors) {
            ParkingSpot spot = candidate.floor.reserveSpot(acceptableTypes, vehicle);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }
}
