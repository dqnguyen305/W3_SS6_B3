package com.example.demo.service;

import com.example.demo.dto.TicketRequest;
import com.example.demo.dto.TicketResponse;
import com.example.demo.model.ParkingTicket;
import com.example.demo.model.Vehicle;
import com.example.demo.model.Zone;
import com.example.demo.repository.ParkingTicketRepository;
import com.example.demo.repository.VehicleRepository;
import com.example.demo.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ParkingServiceImpl implements ParkingService {

    private final VehicleRepository vehicleRepository;
    private final ZoneRepository zoneRepository;
    private final ParkingTicketRepository parkingTicketRepository;

    public ParkingServiceImpl(VehicleRepository vehicleRepository,
                              ZoneRepository zoneRepository,
                              ParkingTicketRepository parkingTicketRepository) {
        this.vehicleRepository = vehicleRepository;
        this.zoneRepository = zoneRepository;
        this.parkingTicketRepository = parkingTicketRepository;
    }

    @Override
    @Transactional // Đảm bảo tính toàn vẹn dữ liệu
    public TicketResponse checkIn(TicketRequest req) {
        // 1. Kiểm tra sự tồn tại của Vehicle và Zone
        Vehicle vehicle = vehicleRepository.findById(req.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy phương tiện với ID: " + req.getVehicleId()));

        Zone zone = zoneRepository.findById(req.getZoneId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy khu vực đỗ với ID: " + req.getZoneId()));

        // Kiểm tra xem xe này hiện tại đã ở sẵn trong bãi chưa (tránh trùng lặp)
        if (parkingTicketRepository.findFirstByVehicleIdAndCheckOutTimeIsNullOrderByIdDesc(vehicle.getId()).isPresent()) {
            throw new RuntimeException("Lỗi: Phương tiện này hiện tại đang ở trong bãi, không thể check-in tiếp!");
        }

        // 2. Kiểm tra sức chứa bãi đỗ
        if (zone.getOccupiedSpots() >= zone.getCapacity()) {
            throw new RuntimeException("Lỗi: Khu vực " + zone.getName() + " đã hết chỗ trống!");
        }

        // 3. Cập nhật số chỗ đã dùng (+1) của Zone
        zone.setOccupiedSpots(zone.getOccupiedSpots() + 1);
        zoneRepository.save(zone);

        // 4. Khởi tạo và lưu thông tin ParkingTicket mới
        ParkingTicket ticket = new ParkingTicket();
        ticket.setVehicle(vehicle);
        ticket.setZone(zone);
        ticket.setCheckInTime(LocalDateTime.now());

        ParkingTicket savedTicket = parkingTicketRepository.save(ticket);

        // 5. Trả về thông tin DTO kết quả
        return new TicketResponse(
                savedTicket.getId(),
                vehicle.getLicensePlate(),
                zone.getName(),
                savedTicket.getCheckInTime(),
                savedTicket.getCheckOutTime()
        );
    }

    @Override
    @Transactional // Đảm bảo tính toàn vẹn dữ liệu
    public TicketResponse checkOut(Long vehicleId) {
        // 1. Tìm vé xe chưa check-out gần nhất của phương tiện
        ParkingTicket ticket = parkingTicketRepository.findFirstByVehicleIdAndCheckOutTimeIsNullOrderByIdDesc(vehicleId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy lượt gửi xe hợp lệ hoặc xe đã ra khỏi bãi trước đó!"));

        // 2. Cập nhật thời gian Check-out hiện tại
        ticket.setCheckOutTime(LocalDateTime.now());
        ParkingTicket savedTicket = parkingTicketRepository.save(ticket);

        // 3. Giải phóng chỗ đỗ trong Zone tương ứng (-1)
        Zone zone = ticket.getZone();
        if (zone.getOccupiedSpots() > 0) {
            zone.setOccupiedSpots(zone.getOccupiedSpots() - 1);
            zoneRepository.save(zone);
        }

        // 4. Trả về thông tin DTO kết quả
        return new TicketResponse(
                savedTicket.getId(),
                ticket.getVehicle().getLicensePlate(),
                zone.getName(),
                savedTicket.getCheckInTime(),
                savedTicket.getCheckOutTime()
        );
    }
}