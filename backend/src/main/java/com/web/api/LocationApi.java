package com.web.api;

import com.web.dto.request.LocationUpdate;
import com.web.entity.Location;
import com.web.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/location")
@CrossOrigin
public class LocationApi {

    @Autowired
    private LocationService locationService;

    @GetMapping("/public/{id}")
    public ResponseEntity<Location> findById(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.findById(id));
    }


    @GetMapping("/public/facility/{facilityId}/all")
    public ResponseEntity<Page<Location>> findAllByFacility(@PathVariable Long facilityId, Pageable pageable) {
        return ResponseEntity.ok(locationService.findAllByFacility(facilityId, pageable));
    }

    @GetMapping("/public/facility/{facilityId}/list")
    public ResponseEntity<List<Location>> findAllByFacilityList(@PathVariable Long facilityId) {
        return ResponseEntity.ok(locationService.findAllByFacility(facilityId));
    }

    @GetMapping("/public/facility/{facilityId}/initial")
    public ResponseEntity<Location> findInitialLocation(@PathVariable Long facilityId) {
        return ResponseEntity.ok(locationService.findInitialLocation(facilityId));
    }


    @PostMapping("/admin/save")
    public ResponseEntity<Location> save(@RequestBody Location location) {
        return new ResponseEntity<>(locationService.save(location), HttpStatus.CREATED);
    }

    @PostMapping("/admin/update-list")
    public ResponseEntity<?> updateList(@RequestBody List<LocationUpdate> locationUpdates) {
        locationService.updateList(locationUpdates);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/admin/set-initial/{id}")
    public ResponseEntity<Void> setInitial(@PathVariable Long id) {
        locationService.setInitialLocation(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        locationService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
