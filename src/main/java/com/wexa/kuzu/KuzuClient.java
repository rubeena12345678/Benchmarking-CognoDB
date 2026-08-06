package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.Database;

public class KuzuClient {

    private final Database database;
    private final Connection connection;

    public KuzuClient() {

        database = new Database("kuzu-benchmark");
        connection = new Connection(database);

        System.out.println("------------------------------------");
        System.out.println("Connected to KUZU");
        System.out.println("------------------------------------");
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        connection.close();
        database.close();
    }
}