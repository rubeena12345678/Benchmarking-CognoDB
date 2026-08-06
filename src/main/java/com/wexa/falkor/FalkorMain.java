package com.wexa.falkor;

public class FalkorMain {

    public static void main(String[] args) {

        FalkorClient client = new FalkorClient();

        try {

            FalkorDatabaseManager databaseManager =
                    new FalkorDatabaseManager(client);

            databaseManager.resetDatabase();
            databaseManager.createSchema();

            FalkorCsvImporter importer =
                    new FalkorCsvImporter(client);

            importer.importData();

            FalkorBenchmarkRunner runner =
                    new FalkorBenchmarkRunner(client);

            runner.run();

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            client.close();
        }
    }
}