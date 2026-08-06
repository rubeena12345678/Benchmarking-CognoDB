package com.wexa.kuzu;

import com.kuzudb.QueryResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class KuzuMain {

    public static void main(String[] args) {

        deleteDatabase();

        KuzuClient client = new KuzuClient();

        try {

            KuzuDatabaseManager databaseManager =
                    new KuzuDatabaseManager(client);

            databaseManager.createSchema();

            KuzuCsvGenerator.generate(
                    "datasets/facebook/facebook_combined.txt"
            );

            long start = System.currentTimeMillis();

            execute(client, """
                    COPY Person
                    FROM "kuzu-data/persons.csv";
                    """);

            execute(client, """
                    COPY FRIEND
                    FROM "kuzu-data/friends.csv";
                    """);

            long end = System.currentTimeMillis();

            System.out.println();
            System.out.println("========================================");
            System.out.println("Facebook Dataset Imported Successfully");
            System.out.println("Time Taken             : "
                    + String.format("%.2f", (end - start) / 1000.0)
                    + " seconds");
            System.out.println("========================================");

            KuzuBenchmarkRunner runner =
                    new KuzuBenchmarkRunner(client);

            runner.run();

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            client.close();
        }
    }

    private static void execute(KuzuClient client, String query) {

        QueryResult result = client.getConnection().query(query);

        if (!result.isSuccess()) {
            throw new RuntimeException(result.getErrorMessage());
        }

        result.close();
    }

    private static void deleteDatabase() {

        Path database = Path.of("kuzu-benchmark");

        if (!Files.exists(database)) {
            return;
        }

        try {

            Files.walk(database)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });

            System.out.println("Old database deleted.");

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}