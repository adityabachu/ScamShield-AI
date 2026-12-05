package com.scamshield.service;

import com.scamshield.dto.AnalyzeResponse;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DetectionService {
    private static final Map<String, Integer> SIGNALS = new LinkedHashMap<>();
    static {
        SIGNALS.put("Requests an OTP, PIN, password or card details", 30);
        SIGNALS.put("Creates urgency or threatens immediate action", 20);
        SIGNALS.put("Impersonates a bank, police, government or courier", 20);
        SIGNALS.put("Promises a prize, refund, job or unusually high return", 15);
        SIGNALS.put("Pressures the recipient to keep the matter secret", 15);
        SIGNALS.put("Contains a shortened or unusual link", 15);
        SIGNALS.put("Uses payment language such as fee, deposit or transfer", 10);
    }

    public AnalyzeResponse analyze(String raw) {
        String text = raw == null ? "" : raw.trim();
        String lower = text.toLowerCase(Locale.ROOT);
        int score = 0;
        List<String> indicators = new ArrayList<>();
        List<String> phrases = new ArrayList<>();

        score = addIf(lower, score, indicators, phrases,
                SIGNALS.get("Requests an OTP, PIN, password or card details"),
                List.of("otp", "one time password", "pin", "password", "cvv", "card number"),
                "Requests an OTP, PIN, password or card details");
        score = addIf(lower, score, indicators, phrases, 20,
                List.of("immediately", "urgent", "within 24 hours", "account blocked", "last warning",
                        "final notice", "act now", "today only", "arrest warrant"),
                "Creates urgency or threatens immediate action");
        score = addIf(lower, score, indicators, phrases, 20,
                List.of("bank", "rbi", "police", "cbi", "customs", "courier", "income tax", "kyc"),
                "Impersonates a bank, police, government or courier");
        score = addIf(lower, score, indicators, phrases, 15,
                List.of("you have won", "claim your prize", "guaranteed returns", "work from home",
                        "job offer", "refund approved", "investment opportunity"),
                "Promises a prize, refund, job or unusually high return");
        score = addIf(lower, score, indicators, phrases, 15,
                List.of("don't tell anyone", "do not tell anyone", "keep this confidential",
                        "stay on the call", "do not disconnect"),
                "Pressures the recipient to keep the matter secret");
        score = addUrlSignals(text, score, indicators, phrases);
        score = addIf(lower, score, indicators, phrases, 10,
                List.of("pay a fee", "processing fee", "deposit now", "transfer money",
                        "send money", "upi payment", "payment required"),
                "Uses payment language such as fee, deposit or transfer");

        score = Math.min(100, score);
        String verdict = score >= 60 ? "High risk" : score >= 30 ? "Suspicious" : "Low signal detected";
        String category = categorize(lower);
        String summary = score >= 60
                ? "This content contains multiple common scam signals. Do not click links or share information."
                : score >= 30
                ? "Some warning signs were found. Verify independently before taking any action."
                : "Few known scam patterns were detected. This does not guarantee the content is safe.";

        List<String> recommendations = new ArrayList<>();
        recommendations.add("Do not share OTPs, PINs, passwords, CVV or banking details.");
        recommendations.add("Do not click unexpected links or install apps sent by unknown contacts.");
        recommendations.add("Contact the organization using its official app, website or published phone number.");
        if (score >= 30) recommendations.add("Pause the conversation. Do not transfer money under pressure.");
        if (lower.contains("police") || lower.contains("cbi") || lower.contains("arrest"))
            recommendations.add("A caller's claim of authority is not proof. Verify through official channels.");

        return new AnalyzeResponse(score, verdict, category, summary, indicators, phrases,
                recommendations,
                "Prototype assessment only. A low score does not prove a message or URL is safe.");
    }

    private int addIf(String text, int score, List<String> indicators, List<String> phrases,
                      int points, List<String> terms, String label) {
        for (String term : terms) {
            if (text.contains(term)) {
                indicators.add(label);
                phrases.add("\"" + term + "\"");
                return score + points;
            }
        }
        return score;
    }

    private int addUrlSignals(String raw, int score, List<String> indicators, List<String> phrases) {
        Matcher matcher = Pattern.compile("(?i)https?://\\S+|www\\.\\S+").matcher(raw);
        while (matcher.find()) {
            String candidate = matcher.group().replaceAll("[),.!?]+$", "");
            try {
                String normalized = candidate.startsWith("www.") ? "http://" + candidate : candidate;
                String host = URI.create(normalized).getHost();
                if (host == null) continue;
                String h = host.toLowerCase(Locale.ROOT);
                boolean suspicious = h.matches(".*\\d{4,}.*") || h.contains("@")
                        || h.endsWith(".xyz") || h.endsWith(".top") || h.endsWith(".click")
                        || h.endsWith(".zip") || h.split("\\.").length > 4;
                if (suspicious) {
                    indicators.add("URL has an unusual or potentially deceptive domain pattern");
                    phrases.add(candidate);
                    return score + 25;
                }
            } catch (Exception ignored) {
                indicators.add("URL could not be parsed reliably");
                phrases.add(candidate);
                return score + 10;
            }
        }
        return score;
    }

    private String categorize(String text) {
        if (text.contains("kyc") || text.contains("bank") || text.contains("otp")) return "Bank / KYC";
        if (text.contains("police") || text.contains("cbi") || text.contains("arrest")) return "Authority impersonation";
        if (text.contains("courier") || text.contains("parcel") || text.contains("delivery")) return "Courier / parcel";
        if (text.contains("job") || text.contains("salary") || text.contains("work from home")) return "Job scam";
        if (text.contains("investment") || text.contains("returns") || text.contains("trading")) return "Investment scam";
        if (text.contains("won") || text.contains("prize") || text.contains("claim")) return "Prize / reward";
        return "General suspicious communication";
    }
}
