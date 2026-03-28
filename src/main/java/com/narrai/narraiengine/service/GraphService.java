package com.narrai.narraiengine.service;

import com.narrai.narraiengine.dto.RelationshipDTO;
import com.narrai.narraiengine.neo4j.entity.PersonNode;
import com.narrai.narraiengine.neo4j.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GraphService {

    @Autowired
    private PersonRepository personRepository;

    @Transactional
    public void buildGraph(List<PersonNode> characters, List<RelationshipDTO> relationships) {
        // Clear existing graph
        personRepository.deleteAllPersons();

        // Create a map to store persons by name
        Map<String, PersonNode> personMap = new HashMap<>();

        // Save all characters first
        for (PersonNode character : characters) {
            PersonNode savedPerson = personRepository.save(character);
            personMap.put(savedPerson.getName(), savedPerson);
        }

        // Add relationships
        for (RelationshipDTO rel : relationships) {
            PersonNode source = personMap.get(rel.getSource());
            PersonNode target = personMap.get(rel.getTarget());

            if (source != null && target != null) {
                source.addRelationship(target, rel.getType());
                personRepository.save(source);
            }
        }
    }

    public List<PersonNode> getAllPersons() {
        return personRepository.findAllWithRelationships();
    }

    public PersonNode getPersonByName(String name) {
        return personRepository.findPersonWithRelationships(name);
    }
}
