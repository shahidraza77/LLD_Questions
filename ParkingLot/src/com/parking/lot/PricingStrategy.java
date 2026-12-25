package com.parking.lot;

import java.time.Instant;

public interface PricingStrategy {
    int calculateAmount(Ticket ticket, Instant exitTime);
}
