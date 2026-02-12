package com.contacts.controller;

import com.contacts.dto.ContactListDTO;
import com.contacts.service.ContactListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lists")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContactListController {

    private final ContactListService contactListService;

    @GetMapping
    public ResponseEntity<List<ContactListDTO>> getAllContactLists() {
        return ResponseEntity.ok(contactListService.getAllContactLists());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactListDTO> getContactListById(@PathVariable Long id) {
        return ResponseEntity.ok(contactListService.getContactListById(id));
    }

    @PostMapping
    public ResponseEntity<ContactListDTO> createContactList(@RequestBody ContactListDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contactListService.createContactList(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContactList(@PathVariable Long id) {
        contactListService.deleteContactList(id);
        return ResponseEntity.noContent().build();
    }
}