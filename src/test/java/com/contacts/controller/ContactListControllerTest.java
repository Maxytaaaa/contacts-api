package com.contacts.controller;

import com.contacts.dto.ContactListDTO;
import com.contacts.service.ContactListService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContactListController.class)
public class ContactListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ContactListService contactListService;

    private ContactListDTO testList;

    @BeforeEach
    void setUp() {
        testList = new ContactListDTO(1L, "Робота");
    }

    @Test
    @DisplayName("API: Отримати всі списки контактів")
    void testGetAllContactLists() throws Exception {
        List<ContactListDTO> lists = Arrays.asList(
                new ContactListDTO(1L, "Робота"),
                new ContactListDTO(2L, "Друзі")
        );

        when(contactListService.getAllContactLists()).thenReturn(lists);

        mockMvc.perform(get("/api/lists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Робота"))
                .andExpect(jsonPath("$[1].name").value("Друзі"));

        verify(contactListService, times(1)).getAllContactLists();
    }

    @Test
    @DisplayName("API: Отримати список за ID")
    void testGetContactListById() throws Exception {
        when(contactListService.getContactListById(1L)).thenReturn(testList);

        mockMvc.perform(get("/api/lists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Робота"));

        verify(contactListService, times(1)).getContactListById(1L);
    }

    @Test
    @DisplayName("API: Створити новий список")
    void testCreateContactList() throws Exception {
        ContactListDTO newList = new ContactListDTO(null, "Сім'я");
        ContactListDTO savedList = new ContactListDTO(3L, "Сім'я");

        when(contactListService.createContactList(any(ContactListDTO.class)))
                .thenReturn(savedList);

        mockMvc.perform(post("/api/lists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newList)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Сім'я"));

        verify(contactListService, times(1)).createContactList(any(ContactListDTO.class));
    }

    @Test
    @DisplayName("API: Видалити список")
    void testDeleteContactList() throws Exception {
        doNothing().when(contactListService).deleteContactList(1L);

        mockMvc.perform(delete("/api/lists/1"))
                .andExpect(status().isNoContent());

        verify(contactListService, times(1)).deleteContactList(1L);
    }

    @Test
    @DisplayName("API: Порожній список контактів")
    void testGetEmptyContactLists() throws Exception {
        when(contactListService.getAllContactLists()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/lists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}