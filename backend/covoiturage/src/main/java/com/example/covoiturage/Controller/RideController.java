package com.example.covoiturage.Controller;

import com.example.covoiturage.Dto.ActiveRideResponse;
import com.example.covoiturage.Model.Reservation;
import com.example.covoiturage.Model.Ride;
import com.example.covoiturage.Model.User;
import com.example.covoiturage.Repository.ReservationRepository;
import com.example.covoiturage.Repository.RideRepository;
import com.example.covoiturage.Repository.userRepository;
import com.example.covoiturage.Service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    @Autowired
    RideService rideService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    userRepository userRepository;

    @Autowired                  // ✅ was missing
    RideRepository rideRepository;

    // ── your existing endpoints unchanged ──────────────────────

    @PostMapping("/createRide")
    public Ride createRide(@RequestBody Ride ride) {
        Ride createdRide = rideService.createRide(ride);
        return rideService.createRide(createdRide);
    }

    @GetMapping("/getAllRides")
    public List<Ride> getAllRides() {
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) System.out.println("No rides found");
        System.out.println("Fetched Rides: " + rides);
        return rides;
    }

    @GetMapping("/getRideById/{id}")
    public Ride getRideById(@PathVariable Long id) {
        Ride ride = rideService.getRideById(id);
        if (ride == null) System.out.println("Ride not found");
        System.out.println("Fetched Ride: " + ride);
        return ride;
    }

    @GetMapping("/getRidesByDriverId/{driverId}")
    public List<Ride> getRidesByDriverId(@PathVariable Long driverId) {
        List<Ride> rides = rideService.getRidesByDriverId(driverId);
        if (rides.isEmpty()) System.out.println("No rides found");
        System.out.println("Fetched Rides: " + rides);
        return rides;
    }

    @PostMapping("/updateRide/{id}")
    public Ride updateRide(@PathVariable Long id, @RequestBody Ride updatedRide) {
        Ride ride = rideService.updateRide(id, updatedRide);
        if (ride == null) System.out.println("Ride not found");
        System.out.println("Updated Ride: " + ride);
        return ride;
    }

    @DeleteMapping("/deleteRide/{id}")
    public void deleteRide(@PathVariable Long id) {
        rideService.deleteRide(id);
        System.out.println("Ride deleted");
    }

    @PostMapping("/updateAvailableSeats/{rideId}/{seatsBooked}")
    public ResponseEntity<?> updateAvailableSeats(@PathVariable Long rideId, @PathVariable int seatsBooked) {
        return rideService.updateAvailableSeats(rideId, seatsBooked);
    }

    @GetMapping("/searchRides")
    public List<Ride> searchRides(@RequestParam String departurePoint,
                                  @RequestParam String destination,
                                  @RequestParam LocalDateTime departureTime,
                                  @RequestParam Double maxPrice) {
        List<Ride> rides = rideService.searchRides(departurePoint, destination, departureTime, maxPrice);
        if (rides.isEmpty()) System.out.println("No rides found");
        System.out.println("Fetched Rides: " + rides);
        return rides;
    }

    @PostMapping("/handlereservationcancelling/{rideId}/{seats}")
    public ResponseEntity<?> handlereservationCancelling(@PathVariable Long rideId, @PathVariable int seats) {
        return rideService.hanledeletereservation(rideId, seats);
    }

    // ── NEW: active ride for chat ───────────────────────────────

    @GetMapping("/activeRide")
    public ResponseEntity<?> getActiveRide(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Add these debug logs
        System.out.println("=== ACTIVE RIDE DEBUG ===");
        System.out.println("Logged in user: " + me.getUsername() + " | ID: " + me.getId() + " | Role: " + me.getRole());

        if (me.isRider()) {
            List<Ride> myRides = rideRepository.findByDriverId(me.getId());
            System.out.println("Rides found for driver ID " + me.getId() + ": " + myRides.size());
            myRides.forEach(r -> System.out.println("  Ride: " + r.getIdRide() + " | driverId: " + r.getDriverId()));

            if (myRides.isEmpty()) return ResponseEntity.noContent().build();

            Ride ride = myRides.stream()
                    .max(Comparator.comparing(Ride::getCreatedAt))
                    .orElseThrow();

            List<Reservation> reservations = reservationRepository.findByRideId(ride.getIdRide());
            System.out.println("Reservations for ride " + ride.getIdRide() + ": " + reservations.size());
            reservations.forEach(r -> System.out.println("  Reservation userId: " + r.getUserId()));

            if (reservations.isEmpty()) return ResponseEntity.noContent().build();

            User passenger = userRepository.findById(reservations.get(0).getUserId())
                    .orElseThrow(() -> new RuntimeException("Passenger not found"));

            return ResponseEntity.ok(new ActiveRideResponse(
                    ride.getIdRide(),
                    passenger.getUsername(),
                    passenger.getImg()
            ));

        } else {
            List<Reservation> myReservations = reservationRepository.findByUserId(me.getId());
            System.out.println("Reservations found for user ID " + me.getId() + ": " + myReservations.size());
            myReservations.forEach(r -> System.out.println("  Reservation rideId: " + r.getRideId()));

            if (myReservations.isEmpty()) return ResponseEntity.noContent().build();

            Reservation reservation = myReservations.get(myReservations.size() - 1);
            Ride ride = rideRepository.findById(reservation.getRideId())
                    .orElseThrow(() -> new RuntimeException("Ride not found"));

            User driver = userRepository.findById(ride.getDriverId())
                    .orElseThrow(() -> new RuntimeException("Driver not found"));

            return ResponseEntity.ok(new ActiveRideResponse(
                    ride.getIdRide(),
                    driver.getUsername(),
                    driver.getImg()
            ));
        }
    }
}