
package com.scamshield.controller;

import com.scamshield.dto.AnalyzeRequest;
import com.scamshield.dto.AnalyzeResponse;
import com.scamshield.service.DetectionService;
import com.scamshield.service.GeminiService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AnalyzeController {

    private static final Logger log = LoggerFactory.getLogger(AnalyzeController.class);

    private final GeminiService geminiService;
    private final DetectionService detectionService;

    public AnalyzeController(
            GeminiService geminiService,
            DetectionService detectionService) {

        this.geminiService = geminiService;
        this.detectionService = detectionService;
    }

    @GetMapping("/health")
    public String health() {
        return "ScamShield AI API is running";
    }

    @PostMapping("/analyze")
    public AnalyzeResponse analyze(
            @Valid @RequestBody AnalyzeRequest request) {

        try {
            log.info("Starting Gemini scam analysis");

            return geminiService.analyze(request.content());

        } catch (Exception exception) {

            log.error(
                    "Gemini analysis failed. Using rule-based fallback.",
                    exception);

            return detectionService.analyze(request.content());
        }
    }
}
