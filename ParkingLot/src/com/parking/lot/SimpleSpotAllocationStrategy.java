package com.parking.lot;

import java.util.List;

public class SimpleSpotAllocationStrategy implements SpotAllocationStrategy {
    @Override
    public ParkingSpot findSpot(Vehicle vehicle, List<ParkingSpot> spots) {
        SpotType required = requiredSpot(vehicle.getVehicleType());
        for (ParkingSpot spot : spots) {
            if (spot.isFree() && spot.getSpotType() == required) {
                return spot;
            }
        }
        return null;
    }

    private SpotType requiredSpot(VehicleType type) {
        return switch (type) {
            case BIKE -> SpotType.BIKE;
            case CAR -> SpotType.CAR;
            case TRUCK -> SpotType.TRUCK;
        };
    }
}
