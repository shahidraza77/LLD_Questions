package com.parking.lot;

public class ParkingSpot {

    private final String id;
    private final SpotType spotType;
    private Vehicle parkedVehicle;  // null for free

    public ParkingSpot(String id, SpotType spotType) {
        this.id = id;
        this.spotType = spotType;
    }

    public boolean isFree(){
                    return parkedVehicle==null;
    }

    public void park(Vehicle vehicle){
            if(!isFree())
                throw new IllegalStateException("spot is already occupied");
            this.parkedVehicle=vehicle;
    }

    public Vehicle unpark(){
         if(isFree())
             throw new IllegalStateException("Spot is already free");
         Vehicle v= this.parkedVehicle;
         this.parkedVehicle=null;
         return v;
    }

    public String getId() {
        return id;
    }

    public SpotType getSpotType() {
        return spotType;
    }


}
