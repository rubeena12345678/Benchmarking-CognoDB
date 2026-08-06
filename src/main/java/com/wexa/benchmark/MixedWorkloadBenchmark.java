package com.wexa.benchmark;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.neo4j.driver.Values.parameters;

public class MixedWorkloadBenchmark {

    private static final int THREADS = 10;
    private static final int OPERATIONS = 100;

    private final CognoDbClient client;

    public MixedWorkloadBenchmark(CognoDbClient client) {
        this.client = client;
    }

    public BenchmarkResult runMixedBenchmark() {

        ExecutorService executor =
                Executors.newFixedThreadPool(THREADS);

        List<Future<Long>> futures = new ArrayList<>();

        for (int i = 0; i < OPERATIONS; i++) {

            final int id = i % 4039;

            futures.add(executor.submit(() -> {

                long start = System.nanoTime();

                try (Session session = client.getSession()) {

                    session.run("""
                            MATCH (p:Person {id:$id})
                            RETURN p
                            """,
                            parameters("id", id)).consume();

                    session.run("""
                            MERGE (b:BenchmarkNode {id:$id})
                            """,
                            parameters("id", id)).consume();
                }

                return (System.nanoTime() - start) / 1_000_000;
            }));
        }

        executor.shutdown();

        List<Long> latencies = new ArrayList<>();

        for (Future<Long> future : futures) {

            try {
                latencies.add(future.get());
            } catch (Exception e) {
                throw new RuntimeException(e);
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
                "Mixed Workload",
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