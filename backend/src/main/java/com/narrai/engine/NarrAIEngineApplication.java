package com.narrai.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableNeo4jRepositories(basePackages = "com.narrai.engine.repository.neo4j")
@EnableJpaRepositories(basePackages = "com.narrai.engine.repository.jpa")
public class NarrAIEngineApplication {
    public static void main(String[] args) {
        SpringApplication.run(NarrAIEngineApplication.class, args);
    }
}
