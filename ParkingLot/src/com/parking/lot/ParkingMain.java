package com.parking.lot;

import com.parking.lot.enums.PaymentMode;
import com.parking.lot.enums.SpotType;
import com.parking.lot.enums.VehicleType;
import com.parking.lot.model.ParkingFloor;
import com.parking.lot.model.ParkingSpot;
import com.parking.lot.model.PaymentReceipt;
import com.parking.lot.model.Ticket;
import com.parking.lot.model.Vehicle;
import com.parking.lot.service.ParkingLot;
import com.parking.lot.strategy.allocation.LowestFloorFirstStrategy;
import com.parking.lot.strategy.pricing.HourlyPricingStrategy;

public class ParkingMain {
    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot(
                new LowestFloorFirstStrategy(),
                new HourlyPricingStrategy()
        );

        ParkingFloor floor1 = new ParkingFloor(1);
        ParkingFloor floor2 = new ParkingFloor(2);
        lot.addFloor(floor1);
        lot.addFloor(floor2);

        lot.addSpot(1, new ParkingSpot("B1", SpotType.BIKE, 1));
        lot.addSpot(1, new ParkingSpot("C1", SpotType.CAR, 1));
        lot.addSpot(1, new ParkingSpot("T1", SpotType.TRUCK, 1));

        lot.addSpot(2, new ParkingSpot("B1", SpotType.BIKE, 2));
        lot.addSpot(2, new ParkingSpot("C1", SpotType.CAR, 2));
        lot.addSpot(2, new ParkingSpot("C2", SpotType.CAR, 2));

        System.out.println("Initial availability: " + lot.getAvailabilityByFloor());

        Vehicle car1 = new Vehicle("DL-01-1234", VehicleType.CAR);
        Ticket t1 = lot.parkVehicle(car1);
        System.out.println("Parked " + car1.getPlate() + " -> Floor: " + t1.getFloorNumber() + " Spot: " + t1.getSpotId());

        Vehicle car2 = new Vehicle("DL-01-1235", VehicleType.CAR);
        Ticket t2 = lot.parkVehicle(car2);
        System.out.println("Parked " + car2.getPlate() + " -> Floor: " + t2.getFloorNumber() + " Spot: " + t2.getSpotId());

        System.out.println("Availability after parking 2 cars: " + lot.getAvailabilityByFloor());
        System.out.println("Total CAR spots free: " + lot.getAvailableCount(SpotType.CAR));

        int due1 = lot.calculateDue(t1.getTicketId());
        System.out.println("Due for " + car1.getPlate() + ": " + due1);

        PaymentReceipt r1 = lot.payAndExit(t1.getTicketId(), PaymentMode.UPI);
        System.out.println("Paid. Receipt: " + r1.getReceiptId()
                + " mode=" + r1.getPaymentMode()
                + " amount=" + r1.getAmount());

        System.out.println("Availability after " + car1.getPlate() + " exits: " + lot.getAvailabilityByFloor());

        Vehicle car3 = new Vehicle("DL-01-1236", VehicleType.CAR);
        Ticket t3 = lot.parkVehicle(car3);
        System.out.println("Parked " + car3.getPlate() + " -> Floor: " + t3.getFloorNumber() + " Spot: " + t3.getSpotId());

        PaymentReceipt r2 = lot.payAndExit(t2.getTicketId(), PaymentMode.CARD);
        PaymentReceipt r3 = lot.payAndExit(t3.getTicketId(), PaymentMode.CASH);
        System.out.println("Paid. Receipt: " + r2.getReceiptId() + " mode=" + r2.getPaymentMode() + " amount=" + r2.getAmount());
        System.out.println("Paid. Receipt: " + r3.getReceiptId() + " mode=" + r3.getPaymentMode() + " amount=" + r3.getAmount());
        System.out.println("Final availability: " + lot.getAvailabilityByFloor());
    }
}