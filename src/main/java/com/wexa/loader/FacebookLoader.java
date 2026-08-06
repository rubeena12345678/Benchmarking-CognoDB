package com.wexa.loader;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Session;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.neo4j.driver.Values.parameters;

public class FacebookLoader {

    private static final int BATCH_SIZE = 1000;

    private final CognoDbClient client;

    public FacebookLoader(CognoDbClient client) {
        this.client = client;
    }

    public void load(String filePath) {

        long startTime = System.currentTimeMillis();

        int relationshipCount = 0;

        List<Map<String, Object>> batch = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath));
             Session session = client.getSession()) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] values = line.split("\\s+");

                Map<String, Object> edge = new HashMap<>();
                edge.put("from", Integer.parseInt(values[0]));
                edge.put("to", Integer.parseInt(values[1]));

                batch.add(edge);
                relationshipCount++;

                if (batch.size() == BATCH_SIZE) {

                    insertBatch(session, batch);

                    System.out.printf("Imported %,d relationships%n", relationshipCount);

                    batch.clear();
                }
            }

            if (!batch.isEmpty()) {
                insertBatch(session, batch);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        long endTime = System.currentTimeMillis();

        System.out.println();
        System.out.println("========================================");
        System.out.println("Facebook Dataset Imported Successfully");
        System.out.printf("Relationships Imported : %,d%n", relationshipCount);
        System.out.printf("Time Taken             : %.2f seconds%n",
                (endTime - startTime) / 1000.0);
        System.out.println("========================================");
    }

    private void insertBatch(Session session, List<Map<String, Object>> batch) {

        session.executeWrite(tx -> {

            tx.run("""
                    UNWIND $rows AS row

                    MERGE (a:Person {id: row.from})
                    MERGE (b:Person {id: row.to})

                    MERGE (a)-[:FRIEND]->(b)
                    """,
                    parameters("rows", batch));

            return null;
        });
    }
}