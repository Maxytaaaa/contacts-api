package com.contacts.service;

import com.contacts.dto.ContactListDTO;
import com.contacts.model.ContactList;
import com.contacts.repository.ContactListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactListService {

    private final ContactListRepository contactListRepository;

    public List<ContactListDTO> getAllContactLists() {
        return contactListRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ContactListDTO getContactListById(Long id) {
        ContactList contactList = contactListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact list not found"));
        return convertToDTO(contactList);
    }

    @Transactional
    public ContactListDTO createContactList(ContactListDTO dto) {
        ContactList contactList = new ContactList();
        contactList.setName(dto.getName());
        ContactList saved = contactListRepository.save(contactList);
        return convertToDTO(saved);
    }

    @Transactional
    public void deleteContactList(Long id) {
        contactListRepository.deleteById(id);
    }

    private ContactListDTO convertToDTO(ContactList contactList) {
        return new ContactListDTO(contactList.getId(), contactList.getName());
    }
}