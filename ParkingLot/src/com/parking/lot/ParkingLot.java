package com.parking.lot;

import java.time.Instant;
import java.util.*;

class ParkingLot {
    private final List<ParkingSpot> spots = new ArrayList<>();
    private final Map<String, Ticket> tickets = new HashMap<>();
    private final Map<String, ParkingSpot> spotsMap = new HashMap<>();
    private final SpotAllocationStrategy allocationStrategy;
    private final PricingStrategy pricingStrategy;

    public ParkingLot(SpotAllocationStrategy allocationStrategy, PricingStrategy pricingStrategy) {
        this.allocationStrategy = allocationStrategy;
        this.pricingStrategy = pricingStrategy;
    }

    public void addSpot(ParkingSpot spot) {
        spots.add(spot);
        spotsMap.put(spot.getId(), spot);
    }

    public List<ParkingSpot> getAllSpots() {
        return Collections.unmodifiableList(spots);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        ParkingSpot spot = allocationStrategy.findSpot(vehicle, spots);
        if (spot == null) {
            throw new IllegalStateException("No spot available for " + vehicle.getVehicleType());
        }
        spot.park(vehicle);
        String ticketId = UUID.randomUUID().toString();
        Ticket ticket = new Ticket(
                ticketId,
                vehicle.getPlate(),
                spot.getId(),
                vehicle.getVehicleType(),
                spot.getSpotType()
        );
        tickets.put(ticketId, ticket);
        return ticket;
    }

    public int calculateDue(String ticketId) {
        Ticket ticket = getActiveTicket(ticketId);
        return pricingStrategy.calculateAmount(ticket, Instant.now());
    }

    public PaymentReceipt payAndExit(String ticketId, PaymentMode mode) {
        Ticket ticket = getActiveTicket(ticketId);
        int amount = pricingStrategy.calculateAmount(ticket, Instant.now());

        // Assume payment success
        PaymentReceipt receipt = new PaymentReceipt(
                UUID.randomUUID().toString(),
                amount,
                PaymentStatus.SUCCESS
        );

        // Free spot
        ParkingSpot spot = findSpotById(ticket.getSpotId());
        spot.unpark();
        ticket.setStatus(TicketStatus.PAID);
        return receipt;
    }

    private Ticket getActiveTicket(String ticketId) {
        Ticket t = tickets.get(ticketId);
        if (t == null) {
            throw new IllegalArgumentException("Invalid ticket");
        }
        if (t.getStatus() != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket not active");
        }
        return t;
    }

    private ParkingSpot findSpotById(String spotId) {
        return spotsMap.get(spotId);
    }
}

