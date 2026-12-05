package com.scamshield.dto;

import jakarta.validation.constraints.NotBlank;

public record AnalyzeRequest(@NotBlank(message = "Please enter a message or URL to analyze.")
                             String content) {}
