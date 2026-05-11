package com.ffl.backend.infrastructure.monitoring;

public class ExecutionTimer {

    private long startTime;

    public void start() {
        startTime = System.currentTimeMillis();
    }

    public long stop() {
        return System.currentTimeMillis() - startTime;
    }

}