package com.xdinglu.rag;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SimpleVectorMatcher {

    /** 直接命中阈值：>= 该分值时认为可以直接返回 FAQ 答案 */
    public static final double HIT_THRESHOLD = 0.8;

    /** 相关阈值：>= 该分值时认为相关，可作为 LLM 上下文参考 */
    public static final double RELATED_THRESHOLD = 0.2;

    /**
     * 严格匹配：用于直接命中 FAQ
     */
    public Optional<FaqEntry> match(String query, List<FaqEntry> entries) {
        List<Scored<FaqEntry>> ranked = rank(query, entries);
        if (ranked.isEmpty()) return Optional.empty();
        Scored<FaqEntry> top = ranked.get(0);
        if (top.score >= HIT_THRESHOLD) {
            return Optional.of(top.value);
        }
        return Optional.empty();
    }

    /**
     * 召回 Top-N 相关 FAQ（用于作为 LLM 上下文），过滤掉相关度过低的
     */
    public List<FaqEntry> topRelevant(String query, List<FaqEntry> entries, int topN) {
        List<Scored<FaqEntry>> ranked = rank(query, entries);
        List<FaqEntry> result = new ArrayList<>();
        for (Scored<FaqEntry> s : ranked) {
            if (result.size() >= topN) break;
            if (s.score < RELATED_THRESHOLD) break;
            result.add(s.value);
        }
        return result;
    }

    private List<Scored<FaqEntry>> rank(String query, List<FaqEntry> entries) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        Map<String, Double> queryVec = tokenize(query);

        List<Scored<FaqEntry>> list = new ArrayList<>();
        for (FaqEntry entry : entries) {
            String text = entry.getQuestion() + " " + entry.getKeywords();
            Map<String, Double> entryVec = tokenize(text);
            double score = cosineSimilarity(queryVec, entryVec);
            list.add(new Scored<>(entry, score));
        }
        list.sort((a, b) -> Double.compare(b.score, a.score));
        return list;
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

    private record Scored<T>(T value, double score) {}
}
