package com.web.api;

import com.web.entity.DirectionLocation;
import com.web.service.DirectionLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/direction-location")
@CrossOrigin
public class DirectionLocationApi {

    @Autowired
    private DirectionLocationService directionLocationService;

    @GetMapping("/public/from/{locationId}")
    public ResponseEntity<List<DirectionLocation>> findByFromLocation(@PathVariable Long locationId) {
        return ResponseEntity.ok(directionLocationService.findByFromLocation(locationId));
    }

    @PostMapping("/admin/save")
    public ResponseEntity<DirectionLocation> save(@RequestBody DirectionLocation directionLocation) {
        return new ResponseEntity<>(directionLocationService.save(directionLocation), HttpStatus.CREATED);
    }

    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        directionLocationService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
