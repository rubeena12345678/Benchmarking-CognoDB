package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.wexa.benchmark.BenchmarkResult;

public class KuzuTraversalBenchmark {

    private final Connection connection;

    public KuzuTraversalBenchmark(KuzuClient client) {
        this.connection = client.getConnection();
    }

    public BenchmarkResult runOneHopBenchmark() {

        return KuzuBenchmarkUtil.executePreparedBenchmark(
                connection,
                "1-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runTwoHopBenchmark() {

        return KuzuBenchmarkUtil.executePreparedBenchmark(
                connection,
                "2-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }

    public BenchmarkResult runThreeHopBenchmark() {

        return KuzuBenchmarkUtil.executePreparedBenchmark(
                connection,
                "3-Hop Traversal",
                """
                MATCH (p:Person {id:$id})-[:FRIEND]->()-[:FRIEND]->()-[:FRIEND]->(n)
                RETURN count(n)
                """
        );
    }
}