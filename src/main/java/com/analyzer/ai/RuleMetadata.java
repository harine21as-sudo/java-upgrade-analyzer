package com.analyzer.ai;

public class RuleMetadata {

    private final String why;
    private final String impact;
    private final String recommendation;

    public RuleMetadata(String why, String impact, String recommendation) {
        this.why = why;
        this.impact = impact;
        this.recommendation = recommendation;
    }

    public String getWhy() {
        return why;
    }

    public String getImpact() {
        return impact;
    }

    public String getRecommendation() {
        return recommendation;
    }
}