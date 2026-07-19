package com.analyzer.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

import java.time.LocalDateTime;

@Entity
public class ScanResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime scanTime;

    private String targetVersion;   // e.g. "Java 11"

    private int issuesFound;

    @Lob
    private String findingsJson;    // the full list of findings, stored as JSON text

    public ScanResult() {
    }

    public ScanResult(LocalDateTime scanTime, String targetVersion, int issuesFound, String findingsJson) {
        this.scanTime = scanTime;
        this.targetVersion = targetVersion;
        this.issuesFound = issuesFound;
        this.findingsJson = findingsJson;
    }

    public Long getId() { return id; }
    public LocalDateTime getScanTime() { return scanTime; }
    public String getTargetVersion() { return targetVersion; }
    public int getIssuesFound() { return issuesFound; }
    public String getFindingsJson() { return findingsJson; }
}