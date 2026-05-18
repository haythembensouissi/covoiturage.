package com.example.covoiturage.Repository;

import com.example.covoiturage.Model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByRideId(Long rideId);
    Optional<Reservation> findFirstByUserId(Long userId); // needs import: java.util.Optional
}


