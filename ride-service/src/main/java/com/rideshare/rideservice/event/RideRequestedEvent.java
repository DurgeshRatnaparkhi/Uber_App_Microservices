package com.rideshare.rideservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * event published to kafka when a ride is requested. This event will be consumed by the location service to find nearby drivers.
 * TOPIC: ride-requested
 */

@Data
@AllArgsConstructor
public class RideRequestedEvent {

    private String rideId;
    private String riderId;

    //pickup location
    private double pickupLatitude;
    private double pickupLongitude;
    private String pickupAddress;

    //Drop location
    private double dropLatitude;
    private double dropLongitude;
    private String dropAddress;



}
