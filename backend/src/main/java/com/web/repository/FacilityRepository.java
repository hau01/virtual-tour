package com.web.repository;

import com.web.entity.Facility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FacilityRepository extends JpaRepository<Facility, Long> {

    @Query("select f from Facility f where f.name like ?1 or f.address like ?1")
    Page<Facility> findByParam(String search, Pageable pageable);
}
