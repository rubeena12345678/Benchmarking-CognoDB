package com.wexa.kuzu;

public class GenerateCsv {

    public static void main(String[] args) {

        KuzuClient client = new KuzuClient();

        client.getConnection().query("""
                CREATE NODE TABLE Person(
                    id INT64,
                    PRIMARY KEY(id)
                )
                """);

        client.getConnection().query("""
                CREATE REL TABLE FRIEND(
                    FROM Person TO Person
                )
                """);

        client.getConnection().query("""
                COPY Person FROM "kuzu-data/persons.csv";
                """);

        client.getConnection().query("""
                COPY FRIEND FROM "kuzu-data/friends.csv";
                """);

        System.out.println("Import completed successfully.");

        client.close();
    }
}