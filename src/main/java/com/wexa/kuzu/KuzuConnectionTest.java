package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.Database;
import com.kuzudb.QueryResult;

public class KuzuConnectionTest {

    public static void main(String[] args) {

        Database database = new Database("kuzu-db");
        Connection connection = new Connection(database);

        connection.query("DROP TABLE IF EXISTS FRIEND");
        connection.query("DROP TABLE IF EXISTS Person");

        connection.query("""
                CREATE NODE TABLE Person(
                    id INT64,
                    PRIMARY KEY(id)
                )
                """);

        connection.query("""
                CREATE REL TABLE FRIEND(
                    FROM Person TO Person
                )
                """);

        connection.query("CREATE (:Person {id:1})");
        connection.query("CREATE (:Person {id:2})");
        connection.query("CREATE (:Person {id:3})");

        connection.query("""
                MATCH (a:Person {id:1}), (b:Person {id:2})
                CREATE (a)-[:FRIEND]->(b)
                """);

        connection.query("""
                MATCH (a:Person {id:2}), (b:Person {id:3})
                CREATE (a)-[:FRIEND]->(b)
                """);

        System.out.println("===== Traversal =====");

        QueryResult traversal = connection.query("""
                MATCH (p:Person {id:1})-[:FRIEND]->(n)
                RETURN count(n)
                """);

        while (traversal.hasNext()) {
            System.out.println(traversal.getNext());
        }

        System.out.println("===== Aggregation =====");

        QueryResult aggregation = connection.query("""
                MATCH (p:Person)-[:FRIEND]->(f)
                WITH p.id AS id, count(f) AS friends
                RETURN id, friends
                ORDER BY friends DESC
                LIMIT 10
                """);

        while (aggregation.hasNext()) {
            System.out.println(aggregation.getNext());
        }

        System.out.println("===== MERGE =====");

        connection.query("""
                MERGE (b:BenchmarkNode {id:100})
                """);

        connection.query("""
                MERGE (b:BenchmarkNode {id:100})
                """);

        System.out.println("MERGE succeeded.");

        connection.close();
        database.close();
    }
}