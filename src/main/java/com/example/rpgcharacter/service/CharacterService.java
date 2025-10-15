package com.example.rpgcharacter.service;

import com.example.rpgcharacter.model.Character;
import com.example.rpgcharacter.repository.CharacterRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CharacterService {

    private final CharacterRepository characterRepository;

    public CharacterService(CharacterRepository characterRepository) {
        this.characterRepository = characterRepository;
    }

    public Character createCharacter(Character character) {
        return characterRepository.save(character);
    }

    public Optional<Character> updateCharacter(long id, Character characterDetails) {
        return characterRepository.findById(id)
                .map(character -> {
                    character.setName(characterDetails.getName());
                    character.setLevel(characterDetails.getLevel());
                    character.setCharacterClass(characterDetails.getCharacterClass());
                    return characterRepository.save(character);
                });
    }

    public Optional<Character> findCharacterById(long id) {
        return characterRepository.findById(id);
    }
}
