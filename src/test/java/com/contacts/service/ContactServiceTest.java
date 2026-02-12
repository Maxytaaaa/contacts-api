package com.contacts.service;

import com.contacts.dto.ContactDTO;
import com.contacts.model.Contact;
import com.contacts.model.ContactList;
import com.contacts.repository.ContactListRepository;
import com.contacts.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private ContactListRepository contactListRepository;

    @InjectMocks
    private ContactService contactService;

    private Contact testContact;
    private ContactList testContactList;

    @BeforeEach
    void setUp() {
        testContactList = new ContactList();
        testContactList.setId(1L);
        testContactList.setName("Робота");

        testContact = new Contact();
        testContact.setId(1L);
        testContact.setName("Іван Петренко");
        testContact.setPhone("+380501234567");
        testContact.setEmail("ivan@example.com");
        testContact.setContactList(testContactList);
    }

    @Test
    @DisplayName("Service: Отримати всі контакти")
    void testGetAllContacts() {
        when(contactRepository.findAll()).thenReturn(Arrays.asList(testContact));

        List<ContactDTO> contacts = contactService.getAllContacts();

        assertEquals(1, contacts.size());
        assertEquals("Іван Петренко", contacts.get(0).getName());
        verify(contactRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Service: Створити новий контакт")
    void testCreateContact() {
        ContactDTO dto = new ContactDTO(null, "Марія", "+380672345678", "maria@example.com", 1L);

        when(contactListRepository.findById(1L)).thenReturn(Optional.of(testContactList));
        when(contactRepository.save(any(Contact.class))).thenReturn(testContact);

        ContactDTO result = contactService.createContact(dto);

        assertNotNull(result);
        verify(contactListRepository, times(1)).findById(1L);
        verify(contactRepository, times(1)).save(any(Contact.class));
    }

    @Test
    @DisplayName("Service: Оновити контакт")
    void testUpdateContact() {
        ContactDTO updateDto = new ContactDTO(1L, "Іван Updated", "+380999999999", "new@example.com", 1L);

        when(contactRepository.findById(1L)).thenReturn(Optional.of(testContact));
        when(contactRepository.save(any(Contact.class))).thenReturn(testContact);

        ContactDTO result = contactService.updateContact(1L, updateDto);

        assertNotNull(result);
        verify(contactRepository, times(1)).findById(1L);
        verify(contactRepository, times(1)).save(any(Contact.class));
    }

    @Test
    @DisplayName("Service: Видалити контакт")
    void testDeleteContact() {
        doNothing().when(contactRepository).deleteById(1L);

        contactService.deleteContact(1L);

        verify(contactRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Service: Пошук контактів за ім'ям")
    void testSearchContactsByName() {
        when(contactRepository.findByNameContainingIgnoreCase("Іван"))
                .thenReturn(Arrays.asList(testContact));

        List<ContactDTO> results = contactService.searchContactsByName("Іван");

        assertEquals(1, results.size());
        assertEquals("Іван Петренко", results.get(0).getName());
        verify(contactRepository, times(1)).findByNameContainingIgnoreCase("Іван");
    }

    @Test
    @DisplayName("Service: Отримати контакти за ID списку")
    void testGetContactsByListId() {
        when(contactRepository.findByContactListId(1L)).thenReturn(Arrays.asList(testContact));

        List<ContactDTO> contacts = contactService.getContactsByListId(1L);

        assertEquals(1, contacts.size());
        assertEquals(1L, contacts.get(0).getContactListId());
        verify(contactRepository, times(1)).findByContactListId(1L);
    }

    @Test
    @DisplayName("Service: Помилка - список не знайдено")
    void testCreateContactListNotFound() {
        ContactDTO dto = new ContactDTO(null, "Test", "+380000000000", "test@test.com", 999L);

        when(contactListRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> contactService.createContact(dto));
        verify(contactListRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Service: Помилка - контакт не знайдено")
    void testUpdateContactNotFound() {
        ContactDTO dto = new ContactDTO(999L, "Test", "+380000000000", "test@test.com", 1L);

        when(contactRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> contactService.updateContact(999L, dto));
        verify(contactRepository, times(1)).findById(999L);
    }
}