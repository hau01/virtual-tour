package com.web.api;

import com.web.entity.Contact;
import com.web.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/contact")
public class ContactApi {

    @Autowired
    private ContactService contactService;

    @PostMapping("/user/save")
    public ResponseEntity<Contact> createContact(@RequestBody Contact contact) {
        try {
            Contact savedContact = contactService.save(contact);
            return new ResponseEntity<>(savedContact, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/admin/all")
    public ResponseEntity<?> getContacts(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to,
            @RequestParam(required = false, defaultValue = "") String search, Pageable pageable) {
        Page<Contact> contactPage = contactService.findAllByAdmin(from, to, search, pageable);
        return new ResponseEntity<>(contactPage, HttpStatus.OK);
    }


    @DeleteMapping("/admin/delete/{id}")
    public void deleteContact(@PathVariable("id") Long id) {
        contactService.deleteById(id);
    }
}