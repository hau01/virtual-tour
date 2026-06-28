package com.web.service;

import com.web.entity.Facility;
import com.web.exception.MessageException;
import com.web.repository.FacilityRepository;
import com.web.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FacilityService {

    @Autowired
    private FacilityRepository facilityRepository;

    @Autowired
    private LocationRepository locationRepository;

    public List<Facility> findAll() {
        return facilityRepository.findAll();
    }

    public Page<Facility> findAllByParam(String search, Pageable pageable) {
        search = "%" + (search == null ? "" : search) + "%";
        return facilityRepository.findByParam(search, pageable);
    }

    public Facility findById(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new MessageException("Không tìm thấy cơ sở với id: " + id, 404));
    }

    @Transactional
    public Facility save(Facility facility) {
        if (!StringUtils.hasText(facility.getName())) {
            throw new MessageException("Tên cơ sở không được để trống", 400);
        }

        if (facility.getId() == null) {
            // tạo mới
            facility.setCreatedDate(LocalDateTime.now());
            facility.setNumView(0);
        } else {
            // cập nhật - giữ lại các field hệ thống quản lý, không cho client ghi đè
            Facility existing = findById(facility.getId());
            facility.setCreatedDate(existing.getCreatedDate());
            facility.setNumView(existing.getNumView());
        }

        return facilityRepository.save(facility);
    }

    @Transactional
    public void deleteById(Long id) {
        Facility facility = findById(id);

        long locationCount = locationRepository.countByFacilityId(id);
        if (locationCount > 0) {
            throw new MessageException(
                    "Không thể xóa cơ sở vì còn " + locationCount + " địa điểm bên trong, vui lòng xóa các địa điểm trước",
                    400);
        }

        facilityRepository.delete(facility);
    }

    @Transactional
    public void increaseView(Long id) {
        Facility facility = findById(id);
        facility.setNumView(facility.getNumView() == null ? 1 : facility.getNumView() + 1);
        facilityRepository.save(facility);
    }
}
