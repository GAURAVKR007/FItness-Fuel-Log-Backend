package com.ffl.backend.infrastructure.monitoring;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RequestContext {

    private String requestId;

    private String path;

    private String method;

}