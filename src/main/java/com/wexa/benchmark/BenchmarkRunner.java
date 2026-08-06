package com.wexa.benchmark;

import com.wexa.database.CognoDbClient;

public class BenchmarkRunner {

    private final CognoDbClient client;

    public BenchmarkRunner(CognoDbClient client) {
        this.client = client;
    }

    public void run() {

        TraversalBenchmark traversal =
                new TraversalBenchmark(client);

        LookupBenchmark lookup =
                new LookupBenchmark(client);

        AggregationBenchmark aggregation =
                new AggregationBenchmark(client);

        MixedWorkloadBenchmark mixed =
                new MixedWorkloadBenchmark(client);

        System.out.println();
        System.out.println("========== Traversal Benchmarks ==========");

        System.out.println(traversal.runOneHopBenchmark());
        System.out.println(traversal.runTwoHopBenchmark());
        System.out.println(traversal.runThreeHopBenchmark());

        System.out.println();

        System.out.println("========== Lookup Benchmarks ==========");

        System.out.println(lookup.runPointLookupBenchmark());
        System.out.println(lookup.runIndexedLookupBenchmark());

        System.out.println();

        System.out.println("========== Aggregation Benchmark ==========");

        System.out.println(aggregation.runAggregationBenchmark());

        System.out.println();

        System.out.println("========== Mixed Workload Benchmark ==========");

        System.out.println(mixed.runMixedBenchmark());

        System.out.println();

        System.out.println("=============== SUMMARY =================");
        System.out.println("All benchmark categories completed.");
        System.out.println("=========================================");
    }
}