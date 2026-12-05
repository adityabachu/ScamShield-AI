package com.scamshield.dto;

import java.util.List;

public record AnalyzeResponse(
                int riskScore,
                String verdict,
                String category,
                String summary,
                List<String> indicators,
                List<String> suspiciousPhrases,
                List<String> recommendations,
                String disclaimer) {
}