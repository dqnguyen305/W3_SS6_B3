package com.example.demo.controller;

import com.example.demo.dto.TicketRequest; // Nhớ import
import com.example.demo.dto.TicketResponse;
import com.example.demo.service.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/check-in")
    public ResponseEntity<?> checkIn(
            @RequestParam Long vehicleId, // Đổi từ String licensePlate sang Long vehicleId cho đúng logic mới
            @RequestParam Long zoneId) {

        // Bọc dữ liệu vào Object TicketRequest trước khi gọi Service
        TicketRequest request = new TicketRequest();
        request.setVehicleId(vehicleId);
        request.setZoneId(zoneId);

        return ResponseEntity.ok(parkingService.checkIn(request));
    }
}