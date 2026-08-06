package com.wexa.benchmark;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.neo4j.driver.Values.parameters;

public class LookupBenchmark {

    private static final int ITERATIONS = 100;

    private final CognoDbClient client;

    public LookupBenchmark(CognoDbClient client) {
        this.client = client;
    }

    public BenchmarkResult runPointLookupBenchmark() {

        return execute(
                "Point Lookup",
                """
                MATCH (p:Person {id:$id})
                RETURN p
                """
        );
    }

    public BenchmarkResult runIndexedLookupBenchmark() {

        return execute(
                "Indexed Lookup",
                """
                MATCH (p:Person)
                WHERE p.id=$id
                RETURN p
                """
        );
    }

    private BenchmarkResult execute(String name, String query) {

        List<Integer> ids = fetchRandomIds();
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

    private List<Integer> fetchRandomIds() {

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

        return ids.subList(0, Math.min(ids.size(), ITERATIONS));
    }
}