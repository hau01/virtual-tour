package com.web.service;

import com.web.dto.request.LocationUpdate;
import com.web.entity.Facility;
import com.web.entity.Location;
import com.web.exception.MessageException;
import com.web.repository.DirectionLocationRepository;
import com.web.repository.CommentRepository;
import com.web.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private FacilityService facilityService;

    @Autowired
    private DirectionLocationRepository directionLocationRepository;

    @Autowired
    private CommentRepository commentRepository;

    public Location findById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new MessageException("Không tìm thấy địa điểm với id: " + id, 404));
    }


    public Page<Location> findAllByFacility(Long facilityId, Pageable pageable) {
        return locationRepository.findByFacilityId(facilityId, pageable);
    }

    public List<Location> findAllByFacility(Long facilityId) {
        return locationRepository.findByFacilityId(facilityId);
    }


    public Location findInitialLocation(Long facilityId) {
        facilityService.findById(facilityId);
        return locationRepository.findByFacilityIdAndIsInitialTrue(facilityId)
                .orElseThrow(() -> new MessageException("Cơ sở chưa được cấu hình điểm bắt đầu (initial location)", 404));
    }

    @Transactional
    public Location save(Location location) {
        if (!StringUtils.hasText(location.getName())) {
            throw new MessageException("Tên địa điểm không được để trống", 400);
        }
        if (!StringUtils.hasText(location.getImage360())) {
            throw new MessageException("Địa điểm phải có ảnh 360", 400);
        }
        if (location.getFacility() == null || location.getFacility().getId() == null) {
            throw new MessageException("Địa điểm phải thuộc một cơ sở", 400);
        }

        // luôn lấy facility thật từ DB, không tin tưởng object client gửi lên
        Facility facility = facilityService.findById(location.getFacility().getId());
        location.setFacility(facility);

        boolean wantInitial = Boolean.TRUE.equals(location.getIsInitial());
        if (wantInitial) {
            locationRepository.resetInitialByFacility(facility.getId());
        }
        Location saved;
        if (location.getId() == null) {
            if (location.getIsInitial() == null) {
                location.setIsInitial(false);
            }
            // rating chỉ được tính tự động từ comment, không nhận từ client khi tạo mới
            location.setRating(null);
            saved = locationRepository.save(location);
        }
        else {
            Location existing = findById(location.getId());
            // giữ lại rating tính toán từ comment, không cho client tự sửa
            location.setRating(existing.getRating());
            saved = locationRepository.save(location);
        }

//        if (wantInitial) {
//            setInitialLocation(saved.getId());
//            saved.setIsInitial(true);
//            locationRepository.save(saved);
//        }

        return saved;
    }


    @Transactional
    public void setInitialLocation(Long locationId) {
        Location location = findById(locationId);
        locationRepository.resetInitialByFacility(location.getFacility().getId());
        location.setIsInitial(true);
        locationRepository.save(location);
    }

    @Transactional
    public void deleteById(Long id) {
        Location location = findById(id);

        // dọn các liên kết điều hướng (hotspot) tới/đi từ địa điểm này
        directionLocationRepository.deleteAllByLocationId(id);
        // dọn các bình luận gắn với địa điểm này
        commentRepository.deleteAllByLocationId(id);

        locationRepository.delete(location);
    }

    /**
     * Tính lại rating trung bình của 1 địa điểm dựa trên các comment hiện có.
     * Được gọi từ CommentService mỗi khi có comment được thêm/xóa.
     */
    @Transactional
    public void recalcRating(Long locationId) {
        Float avg = commentRepository.avgRatingByLocationId(locationId);
        locationRepository.updateRating(locationId, avg);
    }

    public void updateList(List<LocationUpdate> locationUpdates) {
        for(LocationUpdate l : locationUpdates){
            Location location = locationRepository.findById(l.getId()).orElseThrow();
            location.setViewIn2DMap(true);
            location.setAxisFacilityX(l.getAxisFacilityX());
            location.setAxisFacilityY(l.getAxisFacilityY());
            locationRepository.save(location);
        }
    }
}
