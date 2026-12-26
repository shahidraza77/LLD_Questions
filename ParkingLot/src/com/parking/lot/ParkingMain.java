package com.parking.lot;

public class ParkingMain {
    public static void main(String[] args) throws InterruptedException {
        ParkingLot lot = new ParkingLot(
                new SimpleSpotAllocationStrategy(),
                new HourlyPricingStrategy()
        );
        lot.addSpot(new ParkingSpot("B1", SpotType.BIKE));
        lot.addSpot(new ParkingSpot("C1", SpotType.CAR));
        lot.addSpot(new ParkingSpot("L1", SpotType.BIKE));

        Vehicle car = new Vehicle("DL-01-1234", VehicleType.CAR);
        Ticket t = lot.parkVehicle(car);
        System.out.println("Ticket: " + t.getTicketId() + " Spot: " + t.getSpotId());

        Thread.sleep(2000);
        int due = lot.calculateDue(t.getTicketId());
        System.out.println("Due: " + due);
        Vehicle car2 = new Vehicle("DL-01-1235", VehicleType.CAR);
//        Ticket t2 = lot.parkVehicle(car2);// will get exception bcz spot is full
//        Thread.sleep(2000);
//        int due2 = lot.calculateDue(t2.getTicketId());
//        System.out.println("Due2: " + due2);

        // now first add spot for car then park the car
        lot.addSpot(new ParkingSpot("C2", SpotType.CAR));
        Ticket t2 = lot.parkVehicle(car2);
        System.out.println("Ticket: " + t2.getTicketId() + " Spot: " + t2.getSpotId());
        Thread.sleep(2000);
        int due2 = lot.calculateDue(t2.getTicketId());
        System.out.println("Due2: " + due2);
        PaymentReceipt r = lot.payAndExit(t.getTicketId(), PaymentMode.UPI);
        System.out.println("Paid. Receipt generated: " + r.getReceiptId()+"amount="+r.getAmount());

        PaymentReceipt r2 = lot.payAndExit(t2.getTicketId(), PaymentMode.CARD);
        System.out.println("Paid. Receipt generated: " + r2.getReceiptId()+"amount="+r2.getAmount());
    }
}