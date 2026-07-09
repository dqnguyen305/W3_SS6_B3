package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.TicketRequest;
import com.example.demo.dto.TicketResponse;
import com.example.demo.service.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final ParkingService parkingService;

    public TicketController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    // API thực hiện cho xe vào bãi (Check-in)
    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<TicketResponse>> checkIn(@RequestBody TicketRequest req) {
        TicketResponse response = parkingService.checkIn(req);
        ApiResponse<TicketResponse> apiResponse = new ApiResponse<>(true, "Xe vào bãi thành công!", response);
        return ResponseEntity.ok(apiResponse);
    }

    // API thực hiện cho xe ra khỏi bãi (Check-out)
    @PutMapping("/check-out/{vehicleId}")
    public ResponseEntity<ApiResponse<TicketResponse>> checkOut(@PathVariable Long vehicleId) {
        TicketResponse response = parkingService.checkOut(vehicleId);
        ApiResponse<TicketResponse> apiResponse = new ApiResponse<>(true, "Xe ra khỏi bãi thành công!", response);
        return ResponseEntity.ok(apiResponse);
    }
}