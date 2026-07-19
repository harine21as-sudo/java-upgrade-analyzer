package com.analyzer.parser;

public class Finding {
    private final String ruleId;
    private final String severity;
    private final String message;
    private final int lineNumber;
    private final String snippet;

    public Finding(String ruleId, String severity, String message, int lineNumber, String snippet) {
        this.ruleId = ruleId;
        this.severity = severity;
        this.message = message;
        this.lineNumber = lineNumber;
        this.snippet = snippet;
    }

    public String getRuleId() { return ruleId; }
    public String getSeverity() { return severity; }
    public String getMessage() { return message; }
    public int getLineNumber() { return lineNumber; }
    public String getSnippet() { return snippet; }

    @Override
    public String toString() {
        return String.format("[%s] Line %d (%s): %s%n    >> %s",
                severity, lineNumber, ruleId, message, snippet);
    }
}