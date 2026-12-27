package com.parking.lot.strategy.allocation;

import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.Vehicle;
import java.util.List;

public interface SpotAllocationStrategy {
    ParkingSpot findAndReserve(Vehicle vehicle, List<ParkingFloor> floors);
}
