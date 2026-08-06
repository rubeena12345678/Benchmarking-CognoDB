package com.wexa.falkor;

import com.falkordb.Graph;
import com.wexa.benchmark.BenchmarkResult;

public class FalkorTraversalBenchmark {

    private final Graph graph;

    public FalkorTraversalBenchmark(FalkorClient client) {
        this.graph = client.getGraph();
    }

    public BenchmarkResult runOneHopBenchmark() {

        return FalkorBenchmarkUtil.executePreparedBenchmark(
                graph,
                "1-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runTwoHopBenchmark() {

        return FalkorBenchmarkUtil.executePreparedBenchmark(
                graph,
                "2-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runThreeHopBenchmark() {

        return FalkorBenchmarkUtil.executePreparedBenchmark(
                graph,
                "3-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }
}