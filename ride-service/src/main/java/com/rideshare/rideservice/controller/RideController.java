package com.rideshare.rideservice.controller;

import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.service.RideService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/rides")
@AllArgsConstructor
@Slf4j
public class RideController {

    private final RideService rideService;

    @PostMapping("request")
    public ResponseEntity<RideResponse> requestRide(
           @Valid @RequestBody RideRequest rideRequest){
        log.info("Received ride request: {}", rideRequest.getRiderId());
        RideResponse rideResponse = rideService.requestRide(rideRequest);
        log.info("Ride request processed successfully: {}", rideResponse);
        return new ResponseEntity<>(rideResponse, HttpStatus.CREATED);
    }

    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable String rideId){
        log.info("Fetching ride details for rideId: {}", rideId);
        RideResponse rideResponse = rideService.getRideById(rideId);
        log.info("Ride details fetched successfully: {}", rideResponse);
        return new ResponseEntity<>(rideResponse, HttpStatus.OK);
    }

    @GetMapping("/rider/{riderId}")
    public ResponseEntity<List<RideResponse>> getRideByRider(
            @PathVariable String riderId){
        log.info("Fetching rides for riderId: {}", riderId);
        List<RideResponse> rideResponses = rideService.getRidesByRider(riderId);
        log.info("Rides fetched successfully for riderId: {}", riderId);
        return new ResponseEntity<>(rideResponses, HttpStatus.OK);
    }

    @PutMapping("/{rideId}/start")
    public ResponseEntity<RideResponse> startRide(@PathVariable String rideId){
        log.info("Starting ride for rideId: {}", rideId);
        RideResponse rideResponse = rideService.startRide(rideId);
        log.info("Ride started successfully for rideId: {}", rideId);
        return new ResponseEntity<>(rideResponse, HttpStatus.OK);
    }

    @PutMapping("/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable String rideId){
        log.info("Completing ride for rideId: {}", rideId);
        RideResponse rideResponse = rideService.completeRide(rideId);
        log.info("Ride completed successfully for rideId: {}", rideId);
        return new ResponseEntity<>(rideResponse, HttpStatus.OK);
    }

    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable String rideId){
        log.info("Cancelling ride for rideId: {}", rideId);
        RideResponse rideResponse = rideService.cancelRide(rideId);
        log.info("Ride cancelled successfully for rideId: {}", rideId);
        return new ResponseEntity<>(rideResponse, HttpStatus.OK);
    }

}
