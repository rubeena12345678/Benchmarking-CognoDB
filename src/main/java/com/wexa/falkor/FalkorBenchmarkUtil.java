package com.wexa.falkor;

import com.falkordb.Graph;
import com.wexa.benchmark.BenchmarkResult;

import java.util.*;

public class FalkorBenchmarkUtil {

    private static final int ITERATIONS = 100;

    public static BenchmarkResult executePreparedBenchmark(
            Graph graph,
            String benchmarkName,
            String query
    ) {

        Random random = new Random();

        List<Long> latencies = new ArrayList<>();

        for (int i = 0; i < ITERATIONS; i++) {

            Map<String, Object> params = new HashMap<>();
            params.put("id", random.nextInt(4039));

            long start = System.nanoTime();

            graph.query(query, params);

            long end = System.nanoTime();

            latencies.add((end - start) / 1_000_000);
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
                benchmarkName,
                avg,
                min,
                p50,
                p95,
                p99,
                max
        );
    }
}