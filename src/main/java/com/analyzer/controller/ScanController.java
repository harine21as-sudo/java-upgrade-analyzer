package com.analyzer.controller;

import com.analyzer.model.ScanResult;
import com.analyzer.model.ScanResultRepository;
import com.analyzer.parser.FileFindings;
import com.analyzer.parser.Finding;
import com.analyzer.parser.RuleEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@RestController
public class ScanController {

    private final RuleEngine ruleEngine = new RuleEngine();
    private final ScanResultRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ScanController(ScanResultRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/scan-project")
    public List<FileFindings> scanProject(@RequestParam("file") MultipartFile zipFile) throws Exception {

        List<FileFindings> allFileResults = new ArrayList<>();

        // Read the uploaded zip directly from memory, no need to save it to disk first
        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {

                // Only process actual .java files, skip folders and other file types
                if (!entry.isDirectory() && entry.getName().endsWith(".java")) {

                    String sourceCode = new String(zis.readAllBytes());

                    try {
                        CompilationUnit cu = StaticJavaParser.parse(sourceCode);
                        List<Finding> findings = ruleEngine.analyze(cu);

                        if (!findings.isEmpty()) {
                            allFileResults.add(new FileFindings(entry.getName(), findings));
                        }
                    } catch (Exception parseError) {
                        // If one file fails to parse (e.g. syntax JavaParser can't handle),
                        // don't crash the whole scan - just note it and continue with the rest
                        allFileResults.add(new FileFindings(entry.getName(),
                                List.of(new Finding("PARSE_ERROR", "LOW",
                                        "Could not parse this file: " + parseError.getMessage(),
                                        -1, ""))));
                    }
                }
                zis.closeEntry();
            }
        }

        // Save the whole project scan as one entry in scan history
        int totalIssues = allFileResults.stream().mapToInt(FileFindings::getIssueCount).sum();
        String resultsJson = objectMapper.writeValueAsString(allFileResults);
        ScanResult result = new ScanResult(LocalDateTime.now(), "Java 11", totalIssues, resultsJson);
        repository.save(result);

        return allFileResults;
    }

    @GetMapping("/history")
    public List<ScanResult> history() {
        return repository.findAll();
    }
}