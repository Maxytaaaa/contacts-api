package com.contacts.controller;

import com.contacts.dto.ContactDTO;
import com.contacts.service.ContactService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContactController.class)
public class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ContactService contactService;

    private ContactDTO testContact;

    @BeforeEach
    void setUp() {
        testContact = new ContactDTO(1L, "Іван Петренко", "+380501234567", "ivan@example.com", 1L);
    }

    @Test
    @DisplayName("API: Отримати всі контакти")
    void testGetAllContacts() throws Exception {
        List<ContactDTO> contacts = Arrays.asList(
                testContact,
                new ContactDTO(2L, "Марія Коваль", "+380672345678", "maria@example.com", 1L)
        );

        when(contactService.getAllContacts()).thenReturn(contacts);

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Іван Петренко"))
                .andExpect(jsonPath("$[1].name").value("Марія Коваль"));

        verify(contactService, times(1)).getAllContacts();
    }

    @Test
    @DisplayName("API: Отримати контакти за ID списку")
    void testGetContactsByListId() throws Exception {
        List<ContactDTO> contacts = Arrays.asList(testContact);

        when(contactService.getContactsByListId(1L)).thenReturn(contacts);

        mockMvc.perform(get("/api/contacts/list/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Іван Петренко"));

        verify(contactService, times(1)).getContactsByListId(1L);
    }

    @Test
    @DisplayName("API: Отримати контакт за ID")
    void testGetContactById() throws Exception {
        when(contactService.getContactById(1L)).thenReturn(testContact);

        mockMvc.perform(get("/api/contacts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Іван Петренко"))
                .andExpect(jsonPath("$.phone").value("+380501234567"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));

        verify(contactService, times(1)).getContactById(1L);
    }

    @Test
    @DisplayName("API: Створити новий контакт")
    void testCreateContact() throws Exception {
        ContactDTO newContact = new ContactDTO(null, "Олег Сидоренко", "+380931234567", "oleg@example.com", 1L);
        ContactDTO savedContact = new ContactDTO(3L, "Олег Сидоренко", "+380931234567", "oleg@example.com", 1L);

        when(contactService.createContact(any(ContactDTO.class))).thenReturn(savedContact);

        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newContact)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Олег Сидоренко"));

        verify(contactService, times(1)).createContact(any(ContactDTO.class));
    }

    @Test
    @DisplayName("API: Оновити контакт")
    void testUpdateContact() throws Exception {
        ContactDTO updatedContact = new ContactDTO(1L, "Іван Петренко Updated", "+380999999999", "newemail@example.com", 1L);

        when(contactService.updateContact(eq(1L), any(ContactDTO.class))).thenReturn(updatedContact);

        mockMvc.perform(put("/api/contacts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedContact)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Іван Петренко Updated"))
                .andExpect(jsonPath("$.phone").value("+380999999999"));

        verify(contactService, times(1)).updateContact(eq(1L), any(ContactDTO.class));
    }

    @Test
    @DisplayName("API: Видалити контакт")
    void testDeleteContact() throws Exception {
        doNothing().when(contactService).deleteContact(1L);

        mockMvc.perform(delete("/api/contacts/1"))
                .andExpect(status().isNoContent());

        verify(contactService, times(1)).deleteContact(1L);
    }

    @Test
    @DisplayName("API: Пошук контактів за ім'ям")
    void testSearchContactsByName() throws Exception {
        List<ContactDTO> searchResults = Arrays.asList(testContact);

        when(contactService.searchContactsByName("Іван")).thenReturn(searchResults);

        mockMvc.perform(get("/api/contacts/search")
                        .param("name", "Іван"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Іван Петренко"));

        verify(contactService, times(1)).searchContactsByName("Іван");
    }

    @Test
    @DisplayName("API: Пошук без результатів")
    void testSearchContactsNoResults() throws Exception {
        when(contactService.searchContactsByName("NonExistent")).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/contacts/search")
                        .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("API: Порожній список контактів для списку")
    void testGetEmptyContactsByListId() throws Exception {
        when(contactService.getContactsByListId(999L)).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/contacts/list/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}