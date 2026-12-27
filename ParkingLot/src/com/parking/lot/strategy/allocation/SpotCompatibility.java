package com.parking.lot.strategy.allocation;

import com.parking.lot.enums.SpotType;
import com.parking.lot.enums.VehicleType;
import java.util.List;

final class SpotCompatibility {
    private SpotCompatibility() {
    }

    static List<SpotType> compatibleSpots(VehicleType vehicleType, boolean allowUpgrade) {
        if (!allowUpgrade) {
            return switch (vehicleType) {
                case BIKE -> List.of(SpotType.BIKE);
                case CAR -> List.of(SpotType.CAR);
                case TRUCK -> List.of(SpotType.TRUCK);
            };
        }
        return switch (vehicleType) {
            case BIKE -> List.of(SpotType.BIKE, SpotType.CAR, SpotType.TRUCK);
            case CAR -> List.of(SpotType.CAR, SpotType.TRUCK);
            case TRUCK -> List.of(SpotType.TRUCK);
        };
    }
}
