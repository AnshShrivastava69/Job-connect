package com.jobconnect.job;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Compares the skills a job requires with the skills a seeker has.
 * Skills are free text, comma / semicolon / slash / newline separated,
 * e.g. "Java, Spring Boot, SQL". Comparison ignores case, spaces, dots and dashes
 * so "Node.js", "nodejs" and "node js" all match each other.
 */
public final class SkillMatcher {

    private SkillMatcher() { }

    public record Result(int score, List<String> matched, List<String> missing) { }

    /** Returns null when the job lists no skills (nothing to match against). */
    public static Result match(String requiredSkills, String seekerSkills) {
        Map<String, String> required = parse(requiredSkills); // key -> display name
        if (required.isEmpty()) return null;

        Map<String, String> have = parse(seekerSkills);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        required.forEach((key, label) -> (have.containsKey(key) ? matched : missing).add(label));

        int score = (int) Math.round(matched.size() * 100.0 / required.size());
        return new Result(score, matched, missing);
    }

    private static Map<String, String> parse(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null) return out;
        for (String part : raw.split("[,;/\\n|]+")) {
            String label = part.trim();
            if (label.isEmpty()) continue;
            String key = label.toLowerCase(Locale.ROOT).replaceAll("[\\s.\\-_]", "");
            if (!key.isEmpty()) out.putIfAbsent(key, label);
        }
        return out;
    }
}
