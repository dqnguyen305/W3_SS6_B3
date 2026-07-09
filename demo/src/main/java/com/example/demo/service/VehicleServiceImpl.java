package com.example.demo.service;

import com.example.demo.dto.PageResponse;
import com.example.demo.dto.VehicleCreateRequest;
import com.example.demo.dto.VehicleResponse;
import com.example.demo.model.Vehicle;
import com.example.demo.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public VehicleResponse createVehicle(VehicleCreateRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setColor(request.getColor());
        vehicle.setType(request.getVehicleType());

        Vehicle saved = vehicleRepository.save(vehicle);
        return new VehicleResponse(saved.getId(), saved.getLicensePlate(), saved.getColor(), saved.getType());
    }

    @Override
    public PageResponse<VehicleResponse> getPagedVehicles(int page, int size, String sortBy, String direction, String keyword) {
        // Xử lý an toàn cho page
        if (page < 0) {
            page = 0;
        }

        // Xử lý an toàn cho sắp xếp (Sort)
        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            Sort.Direction dir = Sort.Direction.ASC;
            if (direction != null && direction.equalsIgnoreCase("DESC")) {
                dir = Sort.Direction.DESC;
            }
            sort = Sort.by(dir, sortBy);
        }

        // Tạo đối tượng Pageable từ PageRequest
        Pageable pageable = PageRequest.of(page, size, sort);

        // Chuẩn hóa keyword trước khi tìm kiếm (nếu rỗng thì gán null)
        String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        // Gọi Repository
        Page<VehicleResponse> vehiclePage = vehicleRepository.findAllByKeyword(searchKeyword, pageable);

        // Đóng gói kết quả vào đối tượng PageResponse
        return new PageResponse<>(
                vehiclePage.getContent(),
                vehiclePage.getNumber(),
                vehiclePage.getSize(),
                vehiclePage.getTotalElements(),
                vehiclePage.getTotalPages(),
                vehiclePage.isLast()
        );
    }
}