package com.web.repository;

import com.web.entity.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {


    @Query("select l from Location l where l.facility.id = ?1")
    List<Location> findByFacilityId(Long facilityId);

    @Query("select l from Location l where l.facility.id = ?1")
    Page<Location> findByFacilityId(Long facilityId, Pageable pageable);

    @Query("select l from Location l where l.facility.id = ?1 and l.isInitial = true")
    Optional<Location> findByFacilityIdAndIsInitialTrue(Long facilityId);

    @Modifying
    @Transactional
    @Query("update Location l set l.isInitial = false where l.facility.id = ?1")
    int resetInitialByFacility(Long facilityId);


    @Modifying
    @Transactional
    @Query("update Location l set l.rating = ?2 where l.id = ?1")
    int updateRating(Long locationId, Float rating);

    long countByFacilityId(Long facilityId);

}
