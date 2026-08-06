package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.QueryResult;
import com.wexa.benchmark.BenchmarkResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KuzuAggregationBenchmark {

    private static final int ITERATIONS = 100;

    private final Connection connection;

    public KuzuAggregationBenchmark(KuzuClient client) {
        this.connection = client.getConnection();
    }

    public BenchmarkResult runAggregationBenchmark() {

        List<Long> latencies = new ArrayList<>();

        String query = """
                MATCH (p:Person)-[:FRIEND]->(f)
                WITH p.id AS id, count(f) AS friends
                RETURN id, friends
                ORDER BY friends DESC
                LIMIT 20
                """;

        for (int i = 0; i < ITERATIONS; i++) {

            long start = System.nanoTime();

            QueryResult result = connection.query(query);

            while (result.hasNext()) {
                result.getNext();
            }

            long end = System.nanoTime();

            latencies.add((end - start) / 1_000_000);

            result.close();
        }

        Collections.sort(latencies);

        long min = latencies.getFirst();
        long max = latencies.getLast();

        double avg = latencies.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        long p50 = latencies.get(latencies.size() / 2);
        long p95 = latencies.get((int) Math.ceil(latencies.size() * 0.95) - 1);
        long p99 = latencies.get((int) Math.ceil(latencies.size() * 0.99) - 1);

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
}