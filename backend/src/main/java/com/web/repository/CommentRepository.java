package com.web.repository;

import com.web.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("select c from Comment c where c.locationId = ?1 order by c.createdDate desc")
    Page<Comment> findByLocationId(Long locationId, Pageable pageable);

    @Query("select avg(c.rating) from Comment c where c.locationId = ?1")
    Float avgRatingByLocationId(Long locationId);

    long countByLocationId(Long locationId);

    @Modifying
    @Transactional
    @Query("delete from Comment c where c.locationId = ?1")
    int deleteAllByLocationId(Long locationId);
}
