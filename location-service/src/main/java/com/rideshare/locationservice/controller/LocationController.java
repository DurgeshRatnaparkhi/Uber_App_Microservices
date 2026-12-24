package com.rideshare.locationservice.controller;

import com.rideshare.locationservice.dto.DriverLocationReq;
import com.rideshare.locationservice.dto.NearByDriverResp;
import com.rideshare.locationservice.service.LocationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/v1/location")
public class LocationController {

    private final LocationService locationService;

    // Driver phone calls this every 3 seconds
    @PostMapping("/drivers/update")
    public ResponseEntity<String> updateDriverLocation(
            @RequestBody DriverLocationReq driverLocationRequest) {

        locationService.updateDriverLocation(driverLocationRequest);

        return ResponseEntity.ok("Driver Location Updated");
    }

    // Matching service calls this when ride is requested
    @GetMapping("/drivers/nearby")
    public ResponseEntity<List<NearByDriverResp>> getNearbyDrivers(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5.0") double radius) {

        return ResponseEntity.ok(
                locationService.findNearbyDrivers(latitude, longitude, radius)
        );
    }

    // Called when driver goes offline
    @DeleteMapping("/drivers/{driverId}")
    public ResponseEntity<String> removeDriver(
            @PathVariable String driverId) {

        locationService.removeDriver(driverId);

        return ResponseEntity.ok("Driver removed successfully");
    }
}