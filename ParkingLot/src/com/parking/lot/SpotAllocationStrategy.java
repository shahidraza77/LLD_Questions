package com.parking.lot;

public interface SpotAllocationStrategy {
 ParkingSpot findSpot(Vehicle vehicle, ParkingLot lot);
}
