package com.ffl.backend.infrastructure.external;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ExternalApiResponse<T> {

    private boolean success;

    private T data;

    private String error;

}