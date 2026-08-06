package com.wexa.benchmark;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AggregationBenchmark {

    private static final int ITERATIONS = 100;

    private final CognoDbClient client;

    public AggregationBenchmark(CognoDbClient client) {
        this.client = client;
    }

    public BenchmarkResult runAggregationBenchmark() {

        List<Long> latencies = new ArrayList<>();

        try (Session session = client.getSession()) {

            for (int i = 0; i < ITERATIONS; i++) {

                long start = System.nanoTime();

                session.run("""
                        MATCH (p:Person)-[:FRIEND]->(f)
                        WITH p.id AS id, count(f) AS friends
                        RETURN id, friends
                        ORDER BY friends DESC
                        LIMIT 20
                        """).consume();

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
                "Aggregation",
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
}