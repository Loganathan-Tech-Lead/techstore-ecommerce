package com.loganathan.techstore.inventory.repository;

import com.loganathan.techstore.inventory.domain.Reservation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> { }
