package com.xdinglu.rag;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class SimpleVectorMatcher {

    private static final double THRESHOLD = 0.8;

    public Optional<FaqEntry> match(String query, List<FaqEntry> entries) {
        if (entries.isEmpty()) return Optional.empty();

        Map<String, Double> queryVec = tokenize(query);

        FaqEntry best = null;
        double bestScore = 0;

        for (FaqEntry entry : entries) {
            String text = entry.getQuestion() + " " + entry.getKeywords();
            Map<String, Double> entryVec = tokenize(text);
            double score = cosineSimilarity(queryVec, entryVec);

            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }

        if (best != null && bestScore >= THRESHOLD) {
            return Optional.of(best);
        }
        return Optional.empty();
    }

    private Map<String, Double> tokenize(String text) {
        Map<String, Double> tf = new HashMap<>();
        String cleaned = text.toLowerCase().replaceAll("[^\\u4e00-\\u9fa5a-z0-9 ]", " ");

        for (String word : cleaned.split("\\s+")) {
            if (word.length() >= 1) {
                tf.merge(word, 1.0, Double::sum);
            }
        }

        StringBuilder chinese = new StringBuilder();
        for (char c : cleaned.toCharArray()) {
            if (c >= 0x4e00 && c <= 0x9fff) {
                chinese.append(c);
            } else {
                if (chinese.length() > 0) addBigrams(tf, chinese.toString());
                chinese.setLength(0);
            }
        }
        if (chinese.length() > 0) addBigrams(tf, chinese.toString());

        return tf;
    }

    private void addBigrams(Map<String, Double> tf, String s) {
        for (int i = 0; i < s.length() - 1; i++) {
            tf.merge(s.substring(i, i + 2), 1.0, Double::sum);
        }
    }

    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        Set<String> allKeys = new HashSet<>(a.keySet());
        allKeys.addAll(b.keySet());

        double dotProduct = 0, normA = 0, normB = 0;
        for (String key : allKeys) {
            double va = a.getOrDefault(key, 0.0);
            double vb = b.getOrDefault(key, 0.0);
            dotProduct += va * vb;
            normA += va * va;
            normB += vb * vb;
        }
        if (normA == 0 || normB == 0) return 0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
