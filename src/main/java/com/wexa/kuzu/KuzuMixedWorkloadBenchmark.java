package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.PreparedStatement;
import com.kuzudb.QueryResult;
import com.kuzudb.Value;
import com.wexa.benchmark.BenchmarkResult;

import java.util.*;
import java.util.concurrent.*;

public class KuzuMixedWorkloadBenchmark {

    private static final int THREADS = 10;
    private static final int OPERATIONS = 100;

    private final Connection connection;

    public KuzuMixedWorkloadBenchmark(KuzuClient client) {
        this.connection = client.getConnection();
    }

    public BenchmarkResult runMixedBenchmark() {

        ExecutorService executor =
                Executors.newFixedThreadPool(THREADS);

        PreparedStatement lookupStatement = connection.prepare("""
                MATCH (p:Person {id:$id})
                RETURN p
                """);

        PreparedStatement mergeStatement = connection.prepare("""
                MERGE (b:BenchmarkNode {id:$id})
                """);

        List<Future<Long>> futures = new ArrayList<>();

        for (int i = 0; i < OPERATIONS; i++) {

            final int id = i % 4039;

            futures.add(executor.submit(() -> {

                Map<String, Value> params = new HashMap<>();
                params.put("id", new Value(id));

                long start = System.nanoTime();

                QueryResult lookup =
                        connection.execute(lookupStatement, params);

                while (lookup.hasNext()) {
                    lookup.getNext();
                }

                lookup.close();

                QueryResult merge =
                        connection.execute(mergeStatement, params);

                while (merge.hasNext()) {
                    merge.getNext();
                }

                merge.close();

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
        long max = latencies.getLast();

        double avg = latencies.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        long p50 = latencies.get(latencies.size() / 2);
        long p95 = latencies.get((int) Math.ceil(latencies.size() * 0.95) - 1);
        long p99 = latencies.get((int) Math.ceil(latencies.size() * 0.99) - 1);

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
}