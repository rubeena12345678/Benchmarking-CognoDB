package com.wexa.benchmark;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.neo4j.driver.Values.parameters;

public class TraversalBenchmark {

    private static final int ITERATIONS = 100;

    private final CognoDbClient client;

    public TraversalBenchmark(CognoDbClient client) {
        this.client = client;
    }

    public BenchmarkResult runOneHopBenchmark() {
        return runTraversalBenchmark(
                "1-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runTwoHopBenchmark() {
        return runTraversalBenchmark(
                "2-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runThreeHopBenchmark() {
        return runTraversalBenchmark(
                "3-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    private BenchmarkResult runTraversalBenchmark(String name, String query) {

        List<Integer> ids = fetchRandomPersonIds();
        List<Long> latencies = new ArrayList<>();

        try (Session session = client.getSession()) {

            for (Integer id : ids) {

                long start = System.nanoTime();

                session.run(query, parameters("id", id)).consume();

                long end = System.nanoTime();

                latencies.add((end - start) / 1_000_000);
            }
        }

        Collections.sort(latencies);

        long min = latencies.getFirst();
        long p50 = percentile(latencies, 50);
        long p95 = percentile(latencies, 95);
        long p99 = percentile(latencies, 99);
        long max = latencies.getLast();

        double avg = latencies.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        return new BenchmarkResult(
                name,
                avg,
                min,
                p50,
                p95,
                p99,
                max
        );
    }

    private long percentile(List<Long> values, int percentile) {

        int index = (int) Math.ceil(percentile / 100.0 * values.size()) - 1;
        index = Math.max(0, Math.min(index, values.size() - 1));
        return values.get(index);
    }

    private List<Integer> fetchRandomPersonIds() {

        List<Integer> ids = new ArrayList<>();

        try (Session session = client.getSession()) {

            List<Record> records = session.run("""
                    MATCH (p:Person)
                    RETURN p.id AS id
                    """).list();

            for (Record record : records) {
                ids.add(record.get("id").asInt());
            }
        }

        Collections.shuffle(ids, new Random());

        return ids.subList(0, Math.min(ITERATIONS, ids.size()));
    }
}