package com.example.rpgcharacter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.rpgcharacter.model.Character;
import com.example.rpgcharacter.repository.CharacterRepository;

@ExtendWith(MockitoExtension.class)
class CharacterServiceTest {

    @Mock
    private CharacterRepository characterRepository;

    @InjectMocks
    private CharacterService characterService;

    @Captor
    private ArgumentCaptor<Character> characterCaptor;

    @Test
    void createCharacter() {
        Character character = new Character(0, "Gandalf", 10, "Wizard");
        characterService.createCharacter(character);

        verify(characterRepository).save(characterCaptor.capture());
        Character capturedCharacter = characterCaptor.getValue();

        assertEquals("Gandalf", capturedCharacter.getName());
        assertEquals(10, capturedCharacter.getLevel());
        assertEquals("Wizard", capturedCharacter.getCharacterClass());
    }

    @Test
    void updateCharacter_whenCharacterExists() {
        Character existingCharacter = new Character(1L, "Aragorn", 8, "Ranger");
        Character characterDetails = new Character(0, "Aragorn", 9, "King");

        when(characterRepository.findById(1L)).thenReturn(Optional.of(existingCharacter));

        characterService.updateCharacter(1L, characterDetails);

        verify(characterRepository).save(characterCaptor.capture());
        Character capturedCharacter = characterCaptor.getValue();

        assertEquals(1L, capturedCharacter.getId());
        assertEquals("Aragorn", capturedCharacter.getName());
        assertEquals(9, capturedCharacter.getLevel());
        assertEquals("King", capturedCharacter.getCharacterClass());
    }

    @Test
    void updateCharacter_whenCharacterDoesNotExist() {
        Character characterDetails = new Character(0, "Legolas", 10, "Elf");

        when(characterRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Character> result = characterService.updateCharacter(1L, characterDetails);

        assertFalse(result.isPresent());
        verify(characterRepository, never()).save(any(Character.class));
    }
}
