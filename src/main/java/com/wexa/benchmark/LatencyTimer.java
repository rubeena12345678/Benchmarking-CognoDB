package com.wexa.benchmark;

public class LatencyTimer {

    private long start;

    public void start() {
        start = System.nanoTime();
    }

    public long stopMillis() {
        return (System.nanoTime() - start) / 1_000_000;
    }

    public long stopMicros() {
        return (System.nanoTime() - start) / 1_000_000;
    }

    public long stopNanos() {
        return System.nanoTime() - start;
    }
}