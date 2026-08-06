package com.wexa.falkor;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.Reader;

public class FalkorCsvImporter {

    private final FalkorClient client;

    public FalkorCsvImporter(FalkorClient client) {
        this.client = client;
    }

    public void importData() throws Exception {

        long start = System.currentTimeMillis();

        importPersons();
        importFriends();

        long end = System.currentTimeMillis();

        System.out.println();
        System.out.println("========================================");
        System.out.println("Facebook Dataset Imported Successfully");
        System.out.println("Time Taken             : "
                + String.format("%.2f", (end - start) / 1000.0)
                + " seconds");
        System.out.println("========================================");
    }

    private void importPersons() throws Exception {

        Reader reader = new FileReader("kuzu-data/persons.csv");

        Iterable<CSVRecord> records =
                CSVFormat.DEFAULT.parse(reader);

        boolean first = true;

        for (CSVRecord record : records) {

            if (first) {
                first = false;
                continue;
            }

            int id = Integer.parseInt(record.get(0));

            client.getGraph().query(String.format("""
                    CREATE (:Person {id:%d})
                    """, id));
        }

        reader.close();

        System.out.println("Persons imported.");
    }

    private void importFriends() throws Exception {

        Reader reader = new FileReader("kuzu-data/friends.csv");

        Iterable<CSVRecord> records =
                CSVFormat.DEFAULT.parse(reader);

        boolean first = true;

        for (CSVRecord record : records) {

            if (first) {
                first = false;
                continue;
            }

            int from = Integer.parseInt(record.get(0));
            int to = Integer.parseInt(record.get(1));

            client.getGraph().query(String.format("""
                    MATCH (a:Person {id:%d}),
                          (b:Person {id:%d})
                    CREATE (a)-[:FRIEND]->(b)
                    """, from, to));
        }

        reader.close();

        System.out.println("Relationships imported.");
    }
}