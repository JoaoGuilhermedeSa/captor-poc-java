package com.example.rpgcharacter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.rpgcharacter.model.Character;
import com.example.rpgcharacter.service.CharacterService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CharacterController.class)
class CharacterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CharacterService characterService;

    @Autowired
    private ObjectMapper objectMapper;

    @Captor
    private ArgumentCaptor<Character> characterCaptor;

    @Test
    void createCharacter() throws Exception {
        Character character = new Character(0, "Gandalf", 10, "Wizard");

        when(characterService.createCharacter(any(Character.class))).thenReturn(character);

        mockMvc.perform(post("/characters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(character)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Gandalf")));

        verify(characterService).createCharacter(characterCaptor.capture());
        Character capturedCharacter = characterCaptor.getValue();
        assertEquals("Gandalf", capturedCharacter.getName());
        assertEquals(10, capturedCharacter.getLevel());
        assertEquals("Wizard", capturedCharacter.getCharacterClass());
    }

    @Test
    void updateCharacter_whenCharacterExists() throws Exception {
        Character existingCharacter = new Character(1L, "Aragorn", 8, "Ranger");
        Character characterDetails = new Character(0, "Aragorn", 9, "King");

        when(characterService.updateCharacter(anyLong(), any(Character.class))).thenReturn(Optional.of(existingCharacter));

        mockMvc.perform(put("/characters/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(characterDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Aragorn")));

        verify(characterService).updateCharacter(anyLong(), characterCaptor.capture());
        Character capturedCharacter = characterCaptor.getValue();
        assertEquals("Aragorn", capturedCharacter.getName());
        assertEquals(9, capturedCharacter.getLevel());
        assertEquals("King", capturedCharacter.getCharacterClass());
    }

    @Test
    void updateCharacter_whenCharacterDoesNotExist() throws Exception {
        Character characterDetails = new Character(0, "Legolas", 10, "Elf");

        when(characterService.updateCharacter(anyLong(), any(Character.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/characters/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(characterDetails)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getCharacterById_whenCharacterExists() throws Exception {
        Character character = new Character(1L, "Gimli", 5, "Dwarf");

        when(characterService.findCharacterById(1L)).thenReturn(Optional.of(character));

        mockMvc.perform(get("/characters/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Gimli")));
    }

    @Test
    void getCharacterById_whenCharacterDoesNotExist() throws Exception {
        when(characterService.findCharacterById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/characters/1"))
                .andExpect(status().isNotFound());
    }
}
