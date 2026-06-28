package com.web.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "location")
@Getter
@Setter
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String image360;

    private Float rating;

    // vị trí của điểm chấm này trên ảnh bản đồ 2D của facility
    private Float axisFacilityX;

    private Float axisFacilityY;

    private Boolean viewIn2DMap;

    @ManyToOne
    private Facility facility;

    private Boolean isInitial = false;

}
