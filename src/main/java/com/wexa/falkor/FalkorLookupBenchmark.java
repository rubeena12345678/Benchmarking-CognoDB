package com.wexa.falkor;

import com.falkordb.Graph;
import com.wexa.benchmark.BenchmarkResult;

public class FalkorLookupBenchmark {

    private final Graph graph;

    public FalkorLookupBenchmark(FalkorClient client) {
        this.graph = client.getGraph();
    }

    public BenchmarkResult runPointLookupBenchmark() {

        return FalkorBenchmarkUtil.executePreparedBenchmark(
                graph,
                "Point Lookup",
                """
                MATCH (p:Person {id:$id})
                RETURN p
                """
        );
    }

    public BenchmarkResult runIndexedLookupBenchmark() {

        return FalkorBenchmarkUtil.executePreparedBenchmark(
                graph,
                "Indexed Lookup",
                """
                MATCH (p:Person)
                WHERE p.id = $id
                RETURN p
                """
        );
    }
}