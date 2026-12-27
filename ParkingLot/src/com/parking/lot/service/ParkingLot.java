package com.parking.lot.service;

import com.parking.lot.enums.PaymentMode;
import com.parking.lot.enums.PaymentStatus;
import com.parking.lot.enums.SpotType;
import com.parking.lot.enums.TicketStatus;
import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.PaymentReceipt;
import com.parking.lot.model.Ticket;
import com.parking.lot.model.Vehicle;
import com.parking.lot.strategy.allocation.SpotAllocationStrategy;
import com.parking.lot.strategy.pricing.PricingStrategy;
import java.time.Clock;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ParkingLot {
    private final Map<Integer, ParkingFloor> floors = new ConcurrentSkipListMap<>();
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final Set<String> activePlates = ConcurrentHashMap.newKeySet();
    private final SpotAllocationStrategy allocationStrategy;
    private final PricingStrategy pricingStrategy;
    private final Clock clock;

    public ParkingLot(SpotAllocationStrategy allocationStrategy, PricingStrategy pricingStrategy) {
        this(allocationStrategy, pricingStrategy, Clock.systemUTC());
    }

    public ParkingLot(SpotAllocationStrategy allocationStrategy, PricingStrategy pricingStrategy, Clock clock) {
        this.allocationStrategy = Objects.requireNonNull(allocationStrategy, "allocationStrategy must not be null");
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy, "pricingStrategy must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public void addFloor(ParkingFloor floor) {
        Objects.requireNonNull(floor, "floor must not be null");
        ParkingFloor existing = floors.putIfAbsent(floor.getFloorNumber(), floor);
        if (existing != null) {
            throw new IllegalArgumentException("Floor already exists: " + floor.getFloorNumber());
        }
    }

    public void addSpot(int floorNumber, ParkingSpot spot) {
        Objects.requireNonNull(spot, "spot must not be null");
        ParkingFloor floor = getFloorOrThrow(floorNumber);
        floor.addSpot(spot);
    }

    public List<Integer> getFloorNumbers() {
        return List.copyOf(floors.keySet());
    }

    public int getAvailableCount(SpotType type) {
        Objects.requireNonNull(type, "type must not be null");
        int total = 0;
        for (ParkingFloor floor : floors.values()) {
            total += floor.getAvailableCount(type);
        }
        return total;
    }

    public Map<Integer, Map<SpotType, Integer>> getAvailabilityByFloor() {
        Map<Integer, Map<SpotType, Integer>> availability = new LinkedHashMap<>();
        for (ParkingFloor floor : floors.values()) {
            availability.put(floor.getFloorNumber(), floor.getAvailability());
        }
        return Collections.unmodifiableMap(availability);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (!activePlates.add(vehicle.getPlate())) {
            throw new IllegalStateException("Vehicle is already parked: " + vehicle.getPlate());
        }

        ParkingSpot spot = null;
        try {
            spot = allocationStrategy.findAndReserve(vehicle, List.copyOf(floors.values()));
            if (spot == null) {
                throw new IllegalStateException("No spot available for " + vehicle.getVehicleType());
            }

            String ticketId = UUID.randomUUID().toString();
            Ticket ticket = new Ticket(
                    ticketId,
                    vehicle.getPlate(),
                    spot.getId(),
                    spot.getFloorNumber(),
                    vehicle.getVehicleType(),
                    spot.getSpotType(),
                    clock.instant()
            );
            tickets.put(ticketId, ticket);
            return ticket;
        } catch (RuntimeException e) {
            if (spot != null) {
                ParkingFloor floor = floors.get(spot.getFloorNumber());
                if (floor != null) {
                    floor.releaseSpot(spot.getId());
                }
            }
            activePlates.remove(vehicle.getPlate());
            throw e;
        }
    }

    public int calculateDue(String ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        synchronized (ticket) {
            ensureActive(ticket);
            return pricingStrategy.calculateAmount(ticket, clock.instant());
        }
    }

    public PaymentReceipt payAndExit(String ticketId, PaymentMode mode) {
        Objects.requireNonNull(mode, "payment mode must not be null");
        Ticket ticket = getTicketOrThrow(ticketId);
        synchronized (ticket) {
            ensureActive(ticket);
            Instant exitTime = clock.instant();
            int amount = pricingStrategy.calculateAmount(ticket, exitTime);

            // Assume payment success
            PaymentReceipt receipt = new PaymentReceipt(
                    UUID.randomUUID().toString(),
                    ticket.getTicketId(),
                    amount,
                    mode,
                    PaymentStatus.SUCCESS,
                    exitTime
            );

            ParkingFloor floor = getFloorOrThrow(ticket.getFloorNumber());
            floor.releaseSpot(ticket.getSpotId());
            ticket.setStatus(TicketStatus.PAID);
            activePlates.remove(ticket.getVehiclePlate());
            return receipt;
        }
    }

    private Ticket getTicketOrThrow(String ticketId) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Invalid ticket");
        }
        Ticket ticket = tickets.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket");
        }
        return ticket;
    }

    private void ensureActive(Ticket ticket) {
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket not active");
        }
    }

    private ParkingFloor getFloorOrThrow(int floorNumber) {
        ParkingFloor floor = floors.get(floorNumber);
        if (floor == null) {
            throw new IllegalArgumentException("Floor not found: " + floorNumber);
        }
        return floor;
    }
}
