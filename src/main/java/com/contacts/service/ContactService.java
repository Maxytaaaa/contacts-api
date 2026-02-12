package com.contacts.service;

import com.contacts.dto.ContactDTO;
import com.contacts.model.Contact;
import com.contacts.model.ContactList;
import com.contacts.repository.ContactListRepository;
import com.contacts.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;
    private final ContactListRepository contactListRepository;

    public List<ContactDTO> getAllContacts() {
        return contactRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ContactDTO> getContactsByListId(Long listId) {
        return contactRepository.findByContactListId(listId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ContactDTO getContactById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        return convertToDTO(contact);
    }

    public List<ContactDTO> searchContactsByName(String name) {
        return contactRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ContactDTO createContact(ContactDTO dto) {
        ContactList contactList = contactListRepository.findById(dto.getContactListId())
                .orElseThrow(() -> new RuntimeException("Contact list not found"));

        Contact contact = new Contact();
        contact.setName(dto.getName());
        contact.setPhone(dto.getPhone());
        contact.setEmail(dto.getEmail());
        contact.setContactList(contactList);

        Contact saved = contactRepository.save(contact);
        return convertToDTO(saved);
    }

    @Transactional
    public ContactDTO updateContact(Long id, ContactDTO dto) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));

        contact.setName(dto.getName());
        contact.setPhone(dto.getPhone());
        contact.setEmail(dto.getEmail());

        Contact updated = contactRepository.save(contact);
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteContact(Long id) {
        contactRepository.deleteById(id);
    }

    private ContactDTO convertToDTO(Contact contact) {
        return new ContactDTO(
                contact.getId(),
                contact.getName(),
                contact.getPhone(),
                contact.getEmail(),
                contact.getContactList().getId()
        );
    }
}