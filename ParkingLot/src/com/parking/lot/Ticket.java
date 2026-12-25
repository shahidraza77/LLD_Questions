package com.parking.lot;

import java.time.Instant;

public class Ticket {
    private final String ticketId;
    private final String vehiclePlate;
    private final String spotId;
    private final Instant entryTime;
    private TicketStatus status;
    private final VehicleType vehicleType;
    private final SpotType spotType;

    public Ticket(String ticketId, String vehiclePlate, String spotId,VehicleType vehicleType, SpotType spotType) {
        this.ticketId = ticketId;
        this.vehiclePlate = vehiclePlate;
        this.spotId = spotId;
        this.entryTime = Instant.now();
        this.status=TicketStatus.ACTIVE;
        this.vehicleType = vehicleType;
        this.spotType = spotType;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public String getSpotId() {
        return spotId;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public SpotType getSpotType() {
        return spotType;
    }
    public void setStatus(TicketStatus status){
        this.status=status;
    }

}
