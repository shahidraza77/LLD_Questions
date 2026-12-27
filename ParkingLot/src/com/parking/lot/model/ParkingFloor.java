package com.parking.lot.model;

import com.parking.lot.enums.SpotType;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ParkingFloor {
    private final int floorNumber;
    private final Map<String, ParkingSpot> spotsById = new HashMap<>();
    private final Map<SpotType, Deque<ParkingSpot>> freeSpotsByType = new EnumMap<>(SpotType.class);

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
        for (SpotType type : SpotType.values()) {
            freeSpotsByType.put(type, new ArrayDeque<>());
        }
    }

    public synchronized void addSpot(ParkingSpot spot) {
        Objects.requireNonNull(spot, "spot must not be null");
        if (spot.getFloorNumber() != floorNumber) {
            throw new IllegalArgumentException(
                    "Spot floor " + spot.getFloorNumber() + " does not match floor " + floorNumber
            );
        }
        if (spotsById.containsKey(spot.getId())) {
            throw new IllegalArgumentException(
                    "Duplicate spot id on floor " + floorNumber + ": " + spot.getId()
            );
        }
        spotsById.put(spot.getId(), spot);
        if (spot.isFree()) {
            freeSpotsByType.get(spot.getSpotType()).addLast(spot);
        }
    }

    public synchronized ParkingSpot reserveSpot(SpotType type, Vehicle vehicle) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        ParkingSpot spot = freeSpotsByType.get(type).pollFirst();
        if (spot == null) {
            return null;
        }
        spot.park(vehicle);
        return spot;
    }

    public synchronized ParkingSpot reserveSpot(List<SpotType> acceptableTypes, Vehicle vehicle) {
        Objects.requireNonNull(acceptableTypes, "acceptableTypes must not be null");
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        for (SpotType type : acceptableTypes) {
            ParkingSpot spot = reserveSpot(type, vehicle);
            if (spot != null) {
                return spot;
            }
        }
        return null;
    }

    public synchronized Vehicle releaseSpot(String spotId) {
        ParkingSpot spot = spotsById.get(spotId);
        if (spot == null) {
            throw new IllegalArgumentException("Spot not found on floor " + floorNumber + ": " + spotId);
        }
        Vehicle vehicle = spot.unpark();
        freeSpotsByType.get(spot.getSpotType()).addLast(spot);
        return vehicle;
    }

    public synchronized int getAvailableCount(SpotType type) {
        Objects.requireNonNull(type, "type must not be null");
        return freeSpotsByType.get(type).size();
    }

    public synchronized int getAvailableCount(List<SpotType> acceptableTypes) {
        Objects.requireNonNull(acceptableTypes, "acceptableTypes must not be null");
        int count = 0;
        for (SpotType type : acceptableTypes) {
            count += freeSpotsByType.get(type).size();
        }
        return count;
    }

    public synchronized Map<SpotType, Integer> getAvailability() {
        Map<SpotType, Integer> snapshot = new EnumMap<>(SpotType.class);
        for (SpotType type : SpotType.values()) {
            snapshot.put(type, freeSpotsByType.get(type).size());
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public int getFloorNumber() {
        return floorNumber;
    }
}
