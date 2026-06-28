package com.web.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "direction_location")
@Getter
@Setter
public class DirectionLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "from_location_id")
    private Location fromLocation;

    @ManyToOne
    @JoinColumn(name = "to_location_id")
    private Location toLocation;

    private String title;

    // Góc quay ngang (Trục X trong hệ tọa độ cầu): giá trị từ -180 đến 180
    private Float yaw;

    // Góc quay dọc (Trục Y trong hệ tọa độ cầu): giá trị từ -90 đến 90
    private Float pitch;
}
