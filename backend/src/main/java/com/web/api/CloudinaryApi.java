package com.web.api;

import com.web.entity.CloudKey;
import com.web.entity.Contact;
import com.web.service.CloudKeyService;
import com.web.service.CloudinaryService;
import com.web.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cloudinary")
public class CloudinaryApi {

    @Autowired
    private CloudKeyService cloudKeyService;

    @PostMapping("/admin/save")
    public ResponseEntity<CloudKey> save(@RequestBody CloudKey cloudKey) {
        CloudKey result = cloudKeyService.saveOrUpdate(cloudKey);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping("/public/findAll")
    public ResponseEntity<?> findAll() throws Exception {
        List<CloudKey> list = cloudKeyService.findAllList();
        return new ResponseEntity<>(list,HttpStatus.OK);
    }

    @GetMapping("/admin/findById")
    public ResponseEntity<?> findById(@RequestParam("id") Long id){
        CloudKey result = cloudKeyService.findById(id);
        return new ResponseEntity<>(result,HttpStatus.OK);
    }


    @DeleteMapping("/admin/delete")
    public ResponseEntity<?> delete(@RequestParam("id") Long id){
        cloudKeyService.delete(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
