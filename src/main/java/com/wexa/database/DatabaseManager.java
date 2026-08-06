package com.wexa.database;

import com.wexa.config.EnvConfig;
import org.neo4j.driver.Session;

public class DatabaseManager {

    private final CognoDbClient client;

    public DatabaseManager(CognoDbClient client) {
        this.client = client;
    }

    public void clearDatabase() {

        try (Session session = client.getSession()) {

            session.executeWrite(tx -> {

                tx.run("""
                        MATCH (n)
                        DETACH DELETE n
                        """);

                return null;
            });

            System.out.println("Database cleared.");
        }
    }

    public void createConstraints() {

        try (Session session = client.getSession()) {

            String query = """
                    CREATE CONSTRAINT person_id_unique IF NOT EXISTS
                    FOR (p:Person)
                    REQUIRE p.id IS UNIQUE
                    """;

            if (EnvConfig.getActiveDatabase().equalsIgnoreCase("MEMGRAPH")) {

                // Memgraph requires schema commands to be executed as an
                // implicit (auto-commit) transaction.
                session.run(query).consume();

            } else {

                session.executeWrite(tx -> {

                    tx.run(query);

                    return null;
                });
            }

            System.out.println("Constraint created.");
        }
    }
}