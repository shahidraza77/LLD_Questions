package com.parking.lot.strategy.pricing;

import com.parking.lot.model.Ticket;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public class HourlyPricingStrategy implements PricingStrategy {
    private static final long SECONDS_PER_HOUR = 3600L;

    @Override
    public int calculateAmount(Ticket ticket, Instant exitTime) {
        Objects.requireNonNull(ticket, "ticket must not be null");
        Objects.requireNonNull(exitTime, "exitTime must not be null");

        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        if (duration.isNegative()) {
            throw new IllegalArgumentException("exitTime must not be before entryTime");
        }

        long totalSeconds = duration.getSeconds();
        if (duration.getNano() > 0) {
            totalSeconds++;
        }

        long hours = (totalSeconds + SECONDS_PER_HOUR - 1) / SECONDS_PER_HOUR;
        if (hours == 0) {
            hours = 1; // Minimum 1 hour charge
        }

        int ratePerHour = switch (ticket.getVehicleType()) {
            case BIKE -> 10;
            case CAR -> 20;
            case TRUCK -> 50;
        };
        return Math.toIntExact(Math.multiplyExact(hours, ratePerHour));
    }
}
