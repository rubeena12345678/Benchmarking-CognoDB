package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.QueryResult;

public class KuzuDatabaseManager {

    private final Connection connection;

    public KuzuDatabaseManager(KuzuClient client) {
        this.connection = client.getConnection();
    }

    public void createSchema() {

        execute("""
                CREATE NODE TABLE IF NOT EXISTS Person(
                    id INT64,
                    PRIMARY KEY(id)
                );
                """);

        execute("""
                CREATE NODE TABLE IF NOT EXISTS BenchmarkNode(
                    id INT64,
                    PRIMARY KEY(id)
                );
                """);

        execute("""
                CREATE REL TABLE IF NOT EXISTS FRIEND(
                    FROM Person TO Person
                );
                """);

        System.out.println("Schema created.");
    }

    private void execute(String query) {

        QueryResult result = connection.query(query);

        if (!result.isSuccess()) {
            throw new RuntimeException(result.getErrorMessage());
        }

        result.close();
    }
}