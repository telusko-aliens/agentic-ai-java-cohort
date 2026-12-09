package com.telusko.lc4j_spring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContentRecord(

        @NotBlank(message = "Topic is required")
        @Size(max = 500)
        String topic,

        @NotBlank(message = "Audience is required")
        @Size(max = 200)
        String audience
) {
}
