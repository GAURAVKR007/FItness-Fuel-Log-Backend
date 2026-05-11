package com.ffl.backend.infrastructure.monitoring;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RequestMetrics {

    private long startTime;

    private long endTime;

    private long duration;

}