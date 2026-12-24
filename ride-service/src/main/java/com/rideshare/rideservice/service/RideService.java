package com.rideshare.rideservice.service;

import com.rideshare.rideservice.RideStatus;
import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.event.RideRequestedEvent;
import com.rideshare.rideservice.model.Ride;
import com.rideshare.rideservice.repository.RideRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class RideService {

    private final RideRepository rideRepository;
    private final KafkaTemplate<String, RideRequestedEvent> kafkaTemplate;

    private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

    //step 1 saved ride to database
    public RideResponse requestRide(RideRequest rideRequest){

        Ride ride=new Ride();
        ride.setRiderId(rideRequest.getRiderId());
        ride.setPickupLatitude(rideRequest.getPickupLatitude());
        ride.setPickupLongitude(rideRequest.getPickupLongitude());
        ride.setDropLatitude(rideRequest.getDropLatitude());
        ride.setDropLongitude(rideRequest.getDropLongitude());
        ride.setPickupAddress(rideRequest.getPickupAddress());
        ride.setDropAddress(rideRequest.getDropAddress());
        ride.setStatus(RideStatus.REQUESTED);
        ride.setEstimatedFare(calculatedEstimateFare(rideRequest));
        Ride savedRide = rideRepository.save(ride);

        RideRequestedEvent event=new RideRequestedEvent(
                savedRide.getId().toString(),
                savedRide.getRiderId(),
                savedRide.getPickupLatitude(),
                savedRide.getPickupLongitude(),
                savedRide.getPickupAddress(),
                savedRide.getDropLatitude(),
                savedRide.getDropLongitude(),
                savedRide.getDropAddress()
        );

        kafkaTemplate.send(RIDE_REQUESTED_TOPIC, event);
        log.info("Published RideRequestedEvent to Kafka for rideId: {}", savedRide.getId());
        rideRepository.save(savedRide);

        return mapToRideResponse(savedRide);
    }

    public void updateRideWithDriver(String rideId, String driverId) {
        Ride ride = rideRepository.findById((rideId))
                .orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));
        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);
        rideRepository.save(ride);
    }

    public RideResponse startRide(String rideId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not fpund"));

        if (ride.getStatus() != RideStatus.ACCEPTED){
            throw new RuntimeException("Ride can not be started"+ride.getStatus());
        }
        ride.setStatus(RideStatus.RIDE_STARED);
        ride.setStartedAt(LocalDateTime.now());
        rideRepository.save(ride);

        return mapToRideResponse(ride);

    }

    public RideResponse completeRide(String rideId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not fpund"));

        if (ride.getStatus() != RideStatus.RIDE_STARED){
            throw new RuntimeException("Ride can not be started"+ride.getStatus());
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        ride.setActualFare(ride.getActualFare());
        rideRepository.save(ride);

        return mapToRideResponse(ride);
    }

    public RideResponse cancelRide(String rideId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));
        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);

        return mapToRideResponse(ride);
    }

    public RideResponse getRideById(String rideId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));

        return mapToRideResponse(ride);
    }

    public List<RideResponse> getRidesByRider(String rideId){
        return  rideRepository.findByRiderIdOrderByCreateAtDesc(rideId)
                   .stream()
                   .map(this::mapToRideResponse)
                   .toList();
    }


    private double calculatedEstimateFare(RideRequest request) {

        // Simplified Haversine distance calculation

        double lat1 = Math.toRadians(request.getPickupLatitude());
        double lat2 = Math.toRadians(request.getDropLatitude());

        double lon1 = Math.toRadians(request.getPickupLongitude());
        double lon2 = Math.toRadians(request.getDropLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(a));

        double distanceKm = 6371 * c;

        // Base fare: 50 Rs + 12 Rs per Km
        double fare = 50 + (distanceKm * 12);

        return Math.round(fare * 100.0) / 100.0;
    }


    private RideResponse mapToRideResponse(Ride ride){
        RideResponse rideResponse=new RideResponse();
        rideResponse.setRideId(ride.getId().toString());
        rideResponse.setRiderId(ride.getRiderId());
        rideResponse.setDriverId(ride.getDriverId());
        rideResponse.setPickupLatitude(ride.getPickupLatitude());
        rideResponse.setPickupLongitude(ride.getPickupLongitude());
        rideResponse.setDropLatitude(ride.getDropLatitude());
        rideResponse.setDropLongitude(ride.getDropLongitude());
        rideResponse.setPickupAddress(ride.getPickupAddress());
        rideResponse.setDropAddress(ride.getDropAddress());
        rideResponse.setRideStatus(ride.getStatus());
        rideResponse.setEstimatedFare(ride.getEstimatedFare());
        rideResponse.setActualFare(ride.getActualFare());
        rideResponse.setCreatedAt(ride.getCreatedAt());
        rideResponse.setUpdatedAt(ride.getUpdatedAt());
        rideResponse.setStartedAt(ride.getStartedAt());
        rideResponse.setCompletedAt(ride.getCompletedAt());

        return rideResponse;
    }

    //step 2 publish event to kafka topic

}
