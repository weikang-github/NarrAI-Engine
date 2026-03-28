package com.narrai.engine.repository.neo4j;

import com.narrai.engine.model.neo4j.CharacterNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterRepository extends Neo4jRepository<CharacterNode, Long> {
    Optional<CharacterNode> findByName(String name);
    
    List<CharacterNode> findByTaskId(String taskId);
    
    @Query("MATCH (c:Character) WHERE ANY(alias IN c.aliases WHERE alias = $alias) RETURN c")
    Optional<CharacterNode> findByAlias(String alias);
    
    @Query("MATCH (c:Character) RETURN c ORDER BY c.appearanceCount DESC LIMIT $limit")
    List<CharacterNode> findTopCharacters(int limit);
    
    @Query("MATCH (c:Character) WHERE c.importance = $importance RETURN c")
    List<CharacterNode> findByImportance(String importance);
    
    @Query("MATCH (c:Character) WHERE toLower(c.name) CONTAINS toLower($keyword) OR ANY(alias IN c.aliases WHERE toLower(alias) CONTAINS toLower($keyword)) RETURN c")
    List<CharacterNode> searchCharacters(String keyword);
}
