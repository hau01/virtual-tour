package com.web.repository;

import com.web.entity.DirectionLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;
import java.util.List;

public interface DirectionLocationRepository extends JpaRepository<DirectionLocation, Long> {

    @Query("select d from DirectionLocation d where d.fromLocation.id = ?1")
    List<DirectionLocation> findByFromLocationId(Long fromLocationId);

    @Query("select count(d) > 0 from DirectionLocation d where d.fromLocation.id = ?1 and d.toLocation.id = ?2")
    boolean existsByFromLocationIdAndToLocationId(Long fromLocationId, Long toLocationId);

    @Modifying
    @Transactional
    @Query("delete from DirectionLocation d where d.fromLocation.id = ?1 or d.toLocation.id = ?1")
    int deleteAllByLocationId(Long locationId);
}
