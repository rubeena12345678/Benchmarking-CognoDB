package com.wexa.falkor;

public class FalkorBenchmarkRunner {

    private final FalkorClient client;

    public FalkorBenchmarkRunner(FalkorClient client) {
        this.client = client;
    }

    public void run() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("FalkorDB Benchmark Runner");
        System.out.println("========================================");

        FalkorTraversalBenchmark traversal =
                new FalkorTraversalBenchmark(client);

        FalkorLookupBenchmark lookup =
                new FalkorLookupBenchmark(client);

        FalkorAggregationBenchmark aggregation =
                new FalkorAggregationBenchmark(client);

        FalkorMixedWorkloadBenchmark mixed =
                new FalkorMixedWorkloadBenchmark(client);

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