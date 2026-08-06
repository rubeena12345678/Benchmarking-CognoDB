package com.wexa.kuzu;

import com.wexa.loader.FacebookEdge;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;

import java.io.FileReader;
import java.util.HashSet;
import java.util.Set;

public class KuzuFacebookLoader {

    private final KuzuClient client;

    public KuzuFacebookLoader(KuzuClient client) {
        this.client = client;
    }

    public void importDataset(String filePath) throws Exception {

        var connection = client.getConnection();

        Set<Integer> insertedNodes = new HashSet<>();

        int relationshipCount = 0;

        long start = System.currentTimeMillis();

        try (CSVParser parser = CSVFormat.DEFAULT
                .builder()
                .setDelimiter(' ')
                .build()
                .parse(new FileReader(filePath))) {

            for (var record : parser) {

                int from = Integer.parseInt(record.get(0));
                int to = Integer.parseInt(record.get(1));

                if (insertedNodes.add(from)) {
                    connection.query(String.format(
                            "CREATE (:Person {id:%d});",
                            from
                    ));
                }

                if (insertedNodes.add(to)) {
                    connection.query(String.format(
                            "CREATE (:Person {id:%d});",
                            to
                    ));
                }

                connection.query(String.format("""
                        MATCH (a:Person),(b:Person)
                        WHERE a.id=%d AND b.id=%d
                        CREATE (a)-[:FRIEND]->(b);
                        """, from, to));

                relationshipCount++;

                if (relationshipCount % 1000 == 0) {
                    System.out.printf(
                            "Imported %,d relationships%n",
                            relationshipCount
                    );
                }
            }
        }

        long end = System.currentTimeMillis();

        System.out.println();
        System.out.println("========================================");
        System.out.println("Facebook Dataset Imported Successfully");
        System.out.printf("Relationships Imported : %,d%n", relationshipCount);
        System.out.printf("Time Taken             : %.2f seconds%n",
                (end - start) / 1000.0);
        System.out.println("========================================");
    }
}