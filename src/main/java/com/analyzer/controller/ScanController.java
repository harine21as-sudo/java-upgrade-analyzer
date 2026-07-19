package com.analyzer.controller;

import com.analyzer.model.ScanResult;
import com.analyzer.model.ScanResultRepository;
import com.analyzer.parser.Finding;
import com.analyzer.parser.RuleEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class ScanController {

    private final RuleEngine ruleEngine = new RuleEngine();
    private final ScanResultRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Spring automatically provides the repository here - this is called dependency injection
    public ScanController(ScanResultRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/scan")
    public List<Finding> scan(@RequestBody String sourceCode) throws Exception {
        CompilationUnit cu = StaticJavaParser.parse(sourceCode);
        List<Finding> findings = ruleEngine.analyze(cu);

        // Save this scan to the database
        String findingsJson = objectMapper.writeValueAsString(findings);
        ScanResult result = new ScanResult(LocalDateTime.now(), "Java 11", findings.size(), findingsJson);
        repository.save(result);

        return findings;
    }

    @GetMapping("/history")
    public List<ScanResult> history() {
        return repository.findAll();
    }
}