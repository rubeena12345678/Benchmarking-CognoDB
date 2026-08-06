package com.wexa.kuzu;

import com.kuzudb.Connection;
import com.wexa.benchmark.BenchmarkResult;

public class KuzuLookupBenchmark {

    private final Connection connection;

    public KuzuLookupBenchmark(KuzuClient client) {
        this.connection = client.getConnection();
    }

    public BenchmarkResult runPointLookupBenchmark() {

        return KuzuBenchmarkUtil.executePreparedBenchmark(
                connection,
                "Point Lookup",
                """
                MATCH (p:Person {id:$id})
                RETURN p
                """
        );
    }

    public BenchmarkResult runIndexedLookupBenchmark() {

        return KuzuBenchmarkUtil.executePreparedBenchmark(
                connection,
                "Indexed Lookup",
                """
                MATCH (p:Person)
                WHERE p.id = $id
                RETURN p
                """
        );
    }
}