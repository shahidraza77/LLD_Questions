package com.parking.lot;

public class SimpleSpotAllocationStrategy implements SpotAllocationStrategy {
    @Override
    public ParkingSpot findSpot(Vehicle vehicle, ParkingLot lot) {
        SpotType required = requiredSpot(vehicle.getVehicleType());
        for (ParkingSpot spot : lot.getAllSpots()) {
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
