package com.wexa.benchmark;

public class BenchmarkResult {

    private final String benchmarkName;
    private final double averageLatencyMs;
    private final long minLatencyMs;
    private final long p50LatencyMs;
    private final long p95LatencyMs;
    private final long p99LatencyMs;
    private final long maxLatencyMs;

    public BenchmarkResult(
            String benchmarkName,
            double averageLatencyMs,
            long minLatencyMs,
            long p50LatencyMs,
            long p95LatencyMs,
            long p99LatencyMs,
            long maxLatencyMs
    ) {
        this.benchmarkName = benchmarkName;
        this.averageLatencyMs = averageLatencyMs;
        this.minLatencyMs = minLatencyMs;
        this.p50LatencyMs = p50LatencyMs;
        this.p95LatencyMs = p95LatencyMs;
        this.p99LatencyMs = p99LatencyMs;
        this.maxLatencyMs = maxLatencyMs;
    }

    public String getBenchmarkName() {
        return benchmarkName;
    }

    public double getAverageLatencyMs() {
        return averageLatencyMs;
    }

    public long getMinLatencyMs() {
        return minLatencyMs;
    }

    public long getP50LatencyMs() {
        return p50LatencyMs;
    }

    public long getP95LatencyMs() {
        return p95LatencyMs;
    }

    public long getP99LatencyMs() {
        return p99LatencyMs;
    }

    public long getMaxLatencyMs() {
        return maxLatencyMs;
    }

    @Override
    public String toString() {

        return String.format(
                "%s -> Avg: %.3f ms | Min: %d ms | P50: %d ms | P95: %d ms | P99: %d ms | Max: %d ms",
                benchmarkName,
                averageLatencyMs,
                minLatencyMs,
                p50LatencyMs,
                p95LatencyMs,
                p99LatencyMs,
                maxLatencyMs
        );
    }
}