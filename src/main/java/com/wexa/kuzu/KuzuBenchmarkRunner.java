package com.wexa.kuzu;

public class KuzuBenchmarkRunner {

    private final KuzuClient client;

    public KuzuBenchmarkRunner(KuzuClient client) {
        this.client = client;
    }

    public void run() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("Kuzu Benchmark Runner");
        System.out.println("========================================");

        KuzuTraversalBenchmark traversal =
                new KuzuTraversalBenchmark(client);

        KuzuLookupBenchmark lookup =
                new KuzuLookupBenchmark(client);

        KuzuAggregationBenchmark aggregation =
                new KuzuAggregationBenchmark(client);

        KuzuMixedWorkloadBenchmark mixed =
                new KuzuMixedWorkloadBenchmark(client);

        System.out.println();
        System.out.println("========== Traversal ==========");
        System.out.println(traversal.runOneHopBenchmark());
        System.out.println(traversal.runTwoHopBenchmark());
        System.out.println(traversal.runThreeHopBenchmark());

        System.out.println();
        System.out.println("========== Lookup ==========");
        System.out.println(lookup.runPointLookupBenchmark());
        System.out.println(lookup.runIndexedLookupBenchmark());

        System.out.println();
        System.out.println("========== Aggregation ==========");
        System.out.println(aggregation.runAggregationBenchmark());

        System.out.println();
        System.out.println("========== Mixed Workload ==========");
        System.out.println(mixed.runMixedBenchmark());

        System.out.println();
        System.out.println("========================================");
        System.out.println("Benchmark Completed");
        System.out.println("========================================");
    }
}