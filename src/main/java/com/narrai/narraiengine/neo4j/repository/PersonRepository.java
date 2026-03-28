package com.narrai.narraiengine.neo4j.repository;

import com.narrai.narraiengine.neo4j.entity.PersonNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends Neo4jRepository<PersonNode, Long> {

    Optional<PersonNode> findByName(String name);

    @Query("MATCH (p:Person) WHERE p.name = $name OR $name IN p.aliases RETURN p")
    Optional<PersonNode> findByNameOrAlias(String name);

    @Query("MATCH (p:Person) RETURN p")
    List<PersonNode> findAllWithRelationships();

    @Query("MATCH (p:Person {name: $name})-[r]->(related:Person) RETURN p, r, related")
    PersonNode findPersonWithRelationships(String name);

    @Query("MATCH (p:Person) DETACH DELETE p")
    void deleteAllPersons();
}
