package com.web.service;

import com.web.entity.DirectionLocation;
import com.web.entity.Location;
import com.web.exception.MessageException;
import com.web.repository.DirectionLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DirectionLocationService {

    @Autowired
    private DirectionLocationRepository directionLocationRepository;

    @Autowired
    private LocationService locationService;

    public DirectionLocation findById(Long id) {
        return directionLocationRepository.findById(id)
                .orElseThrow(() -> new MessageException("Không tìm thấy liên kết điều hướng với id: " + id, 404));
    }

    public List<DirectionLocation> findByFromLocation(Long fromLocationId) {
        locationService.findById(fromLocationId); // throw 404 nếu địa điểm không tồn tại
        return directionLocationRepository.findByFromLocationId(fromLocationId);
    }

    @Transactional
    public DirectionLocation save(DirectionLocation directionLocation) {
        if (directionLocation.getFromLocation() == null || directionLocation.getFromLocation().getId() == null) {
            throw new MessageException("Phải chọn địa điểm đi (fromLocation)", 400);
        }
        if (directionLocation.getToLocation() == null || directionLocation.getToLocation().getId() == null) {
            throw new MessageException("Phải chọn địa điểm đến (toLocation)", 400);
        }

        Long fromId = directionLocation.getFromLocation().getId();
        Long toId = directionLocation.getToLocation().getId();

        if (fromId.equals(toId)) {
            throw new MessageException("Địa điểm đi và địa điểm đến không được trùng nhau", 400);
        }

        // luôn lấy entity thật từ DB để đảm bảo tồn tại và lấy đúng facility
        Location fromLocation = locationService.findById(fromId);
        Location toLocation = locationService.findById(toId);

        if (!fromLocation.getFacility().getId().equals(toLocation.getFacility().getId())) {
            throw new MessageException("Hai địa điểm trong một liên kết điều hướng phải thuộc cùng một cơ sở", 400);
        }

        if (directionLocation.getYaw() != null
                && (directionLocation.getYaw() < -180f || directionLocation.getYaw() > 180f)) {
            throw new MessageException("Góc quay ngang (yaw) phải nằm trong khoảng -180 đến 180", 400);
        }
        if (directionLocation.getPitch() != null
                && (directionLocation.getPitch() < -90f || directionLocation.getPitch() > 90f)) {
            throw new MessageException("Góc quay dọc (pitch) phải nằm trong khoảng -90 đến 90", 400);
        }

        // chỉ chặn trùng lặp khi tạo mới, không chặn khi đang sửa lại chính bản ghi đó
        if (directionLocation.getId() == null
                && directionLocationRepository.existsByFromLocationIdAndToLocationId(fromId, toId)) {
            throw new MessageException("Đã tồn tại liên kết điều hướng giữa hai địa điểm này", 400);
        }

        directionLocation.setFromLocation(fromLocation);
        directionLocation.setToLocation(toLocation);

        return directionLocationRepository.save(directionLocation);
    }

    @Transactional
    public void deleteById(Long id) {
        DirectionLocation directionLocation = findById(id);
        directionLocationRepository.delete(directionLocation);
    }
}
