package com.web.api;

import com.web.entity.Facility;
import com.web.service.FacilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facility")
@CrossOrigin
public class FacilityApi {

    @Autowired
    private FacilityService facilityService;

    @GetMapping("/public/list")
    public ResponseEntity<Page<Facility>> findAll(
            @RequestParam(required = false, defaultValue = "") String search,
            Pageable pageable) {
        return ResponseEntity.ok(facilityService.findAllByParam(search, pageable));
    }

    @GetMapping("/public/all")
    public ResponseEntity<List<Facility>> findAllNoPaging() {
        return ResponseEntity.ok(facilityService.findAll());
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<Facility> findById(@PathVariable Long id) {
        return ResponseEntity.ok(facilityService.findById(id));
    }

    @PutMapping("/public/increase-view/{id}")
    public ResponseEntity<Void> increaseView(@PathVariable Long id) {
        facilityService.increaseView(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/admin/save")
    public ResponseEntity<Facility> save(@RequestBody Facility facility) {
        return new ResponseEntity<>(facilityService.save(facility), HttpStatus.CREATED);
    }

    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        facilityService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
