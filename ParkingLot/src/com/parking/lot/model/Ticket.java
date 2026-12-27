package com.parking.lot.model;

import com.parking.lot.enums.SpotType;
import com.parking.lot.enums.TicketStatus;
import com.parking.lot.enums.VehicleType;
import java.time.Instant;
import java.util.Objects;

public class Ticket {
    private final String ticketId;
    private final String vehiclePlate;
    private final String spotId;
    private final int floorNumber;
    private final Instant entryTime;
    private TicketStatus status;
    private final VehicleType vehicleType;
    private final SpotType spotType;

    public Ticket(
            String ticketId,
            String vehiclePlate,
            String spotId,
            int floorNumber,
            VehicleType vehicleType,
            SpotType spotType
    ) {
        this(ticketId, vehiclePlate, spotId, floorNumber, vehicleType, spotType, Instant.now());
    }

    public Ticket(
            String ticketId,
            String vehiclePlate,
            String spotId,
            int floorNumber,
            VehicleType vehicleType,
            SpotType spotType,
            Instant entryTime
    ) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("ticketId must not be blank");
        }
        if (vehiclePlate == null || vehiclePlate.isBlank()) {
            throw new IllegalArgumentException("vehiclePlate must not be blank");
        }
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("spotId must not be blank");
        }
        this.ticketId = ticketId;
        this.vehiclePlate = vehiclePlate;
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.entryTime = Objects.requireNonNull(entryTime, "entryTime must not be null");
        this.status = TicketStatus.ACTIVE;
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType must not be null");
        this.spotType = Objects.requireNonNull(spotType, "spotType must not be null");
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

    public int getFloorNumber() {
        return floorNumber;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public synchronized TicketStatus getStatus() {
        return status;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public synchronized void setStatus(TicketStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }
}
