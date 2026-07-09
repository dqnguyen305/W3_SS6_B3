package com.example.demo.repository;

import com.example.demo.model.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    // Tìm vé xe mới nhất chưa check-out của một phương tiện cụ thể
    Optional<ParkingTicket> findFirstByVehicleIdAndCheckOutTimeIsNullOrderByIdDesc(Long vehicleId);
}