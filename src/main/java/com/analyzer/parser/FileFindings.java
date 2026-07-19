package com.analyzer.parser;

import java.util.List;

/**
 * Groups all findings for a single file, so results can be shown
 * "this file has these issues" instead of one flat list.
 */
public class FileFindings {

    private final String filePath;   // e.g. "com/bank/service/UserService.java"
    private final List<Finding> findings;

    public FileFindings(String filePath, List<Finding> findings) {
        this.filePath = filePath;
        this.findings = findings;
    }

    public String getFilePath() { return filePath; }
    public List<Finding> getFindings() { return findings; }
    public int getIssueCount() { return findings.size(); }
}