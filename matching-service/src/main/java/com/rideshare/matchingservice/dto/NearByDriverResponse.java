package com.rideshare.matchingservice.dto;

import lombok.Data;

 /*
   Response received by location service
   when querying for nearby drivers
  */

@Data
public class NearByDriverResponse {

    private String driverId;
    private double latitude;
    private double longitude;
    private double distanceInKm;
}
