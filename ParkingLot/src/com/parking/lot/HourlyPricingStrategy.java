package com.parking.lot;

import java.time.Duration;
import java.time.Instant;

class HourlyPricingStrategy implements PricingStrategy {
    @Override
    public int calculateAmount(Ticket ticket, Instant exitTime) {
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        long hours = (minutes + 59) / 60; // ceil to next hour
        if (hours == 0) {
            hours = 1; // Minimum 1 hour charge if parked for < 1 minute
        }
        int ratePerHour = switch (ticket.getVehicleType()) {
            case BIKE -> 10;
            case CAR -> 20;
            case TRUCK -> 50;
        };
        return (int) (hours * ratePerHour);
    }
}
