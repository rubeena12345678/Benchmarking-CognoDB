package com.wexa;

import com.wexa.benchmark.BenchmarkRunner;
import com.wexa.database.CognoDbClient;
import com.wexa.database.DatabaseManager;
import com.wexa.dataset.DatasetValidator;
import com.wexa.loader.FacebookLoader;

public class Main {

    public static void main(String[] args) {

        CognoDbClient client = new CognoDbClient();

        try {

            DatabaseManager manager = new DatabaseManager(client);

            manager.clearDatabase();
            manager.createConstraints();

            FacebookLoader loader = new FacebookLoader(client);

            loader.load("datasets/facebook/facebook_combined.txt");

            DatasetValidator validator =
                    new DatasetValidator(client);

            validator.validate();

            BenchmarkRunner runner =
                    new BenchmarkRunner(client);

            runner.run();

        } finally {
            client.close();
        }
    }
}