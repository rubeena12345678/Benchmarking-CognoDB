package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.kuzudb.PreparedStatement;
import com.kuzudb.QueryResult;
import com.kuzudb.Value;
import com.wexa.benchmark.BenchmarkResult;

import java.util.*;

public class KuzuBenchmarkUtil {

    private static final int ITERATIONS = 100;

    public static BenchmarkResult executePreparedBenchmark(
            Connection connection,
            String benchmarkName,
            String query
    ) {

        PreparedStatement statement = connection.prepare(query);

        Random random = new Random();

        List<Long> latencies = new ArrayList<>();

        for (int i = 0; i < ITERATIONS; i++) {

            int id = random.nextInt(4039);

            Map<String, Value> params = new HashMap<>();
            params.put("id", new Value(id));

            long start = System.nanoTime();

            QueryResult result =
                    connection.execute(statement, params);

            while (result.hasNext()) {
                result.getNext();
            }

            long end = System.nanoTime();

            latencies.add((end - start) / 1_000_000);

            result.close();
        }

        statement.close();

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