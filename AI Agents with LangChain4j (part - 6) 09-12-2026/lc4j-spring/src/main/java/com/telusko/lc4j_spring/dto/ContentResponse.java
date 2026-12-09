package com.telusko.lc4j_spring.dto;

public record ContentResponse(

        String topic,

        String audience,

        String content,

        long executionTimeMs
) {
}
