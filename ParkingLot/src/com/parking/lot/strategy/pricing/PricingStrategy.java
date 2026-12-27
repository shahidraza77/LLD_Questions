package com.parking.lot.strategy.pricing;

import com.parking.lot.model.Ticket;
import java.time.Instant;

public interface PricingStrategy {
    int calculateAmount(Ticket ticket, Instant exitTime);
}
