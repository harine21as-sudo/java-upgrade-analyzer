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

import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;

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

        Path tempDir = Files.createTempDirectory("scan-upload-");

        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path resolvedPath = tempDir.resolve(entry.getName()).normalize();
                if (!resolvedPath.startsWith(tempDir)) continue;

                if (entry.isDirectory()) {
                    Files.createDirectories(resolvedPath);
                } else {
                    Files.createDirectories(resolvedPath.getParent());
                    Files.copy(zis, resolvedPath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }

        // ✅ EXACT instruction implementation
        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver());

        // Auto-detect every "java" source root inside the uploaded project
        // (handles any folder depth, e.g. symbol-test/src/main/java/...)
        try (var rootPaths = Files.walk(tempDir)) {
            rootPaths.filter(Files::isDirectory)
                    .filter(p -> p.getFileName() != null && p.getFileName().toString().equals("java"))
                    .forEach(javaRoot -> typeSolver.add(new JavaParserTypeSolver(javaRoot)));
        }

        // Fallback: also add tempDir itself in case there's no standard src/main/java layout
        typeSolver.add(new JavaParserTypeSolver(tempDir));

        StaticJavaParser.getConfiguration().setSymbolResolver(new JavaSymbolSolver(typeSolver));

        List<FileFindings> allFileResults = new ArrayList<>();

        try (var paths = Files.walk(tempDir)) {
            List<Path> javaFiles = paths
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();

            for (Path javaFile : javaFiles) {
                try {
                    CompilationUnit cu = StaticJavaParser.parse(javaFile);
                    List<Finding> findings = ruleEngine.analyze(cu);

                    if (!findings.isEmpty()) {
                        String relativePath = tempDir.relativize(javaFile).toString();
                        allFileResults.add(new FileFindings(relativePath, findings));
                    }
                } catch (Exception parseError) {
                    String relativePath = tempDir.relativize(javaFile).toString();
                    allFileResults.add(new FileFindings(
                            relativePath,
                            List.of(new Finding(
                                    "PARSE_ERROR",
                                    "LOW",
                                    "Could not parse this file: " + parseError.getMessage(),
                                    -1,
                                    ""
                            ))
                    ));
                }
            }
        }

        Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(p -> p.toFile().delete());

        int totalIssues = allFileResults.stream()
                .mapToInt(FileFindings::getIssueCount)
                .sum();

        String resultsJson = objectMapper.writeValueAsString(allFileResults);

        ScanResult result = new ScanResult(
                LocalDateTime.now(),
                "Java 11",
                totalIssues,
                resultsJson
        );

        repository.save(result);

        return allFileResults;
    }

    @GetMapping("/history")
    public List<ScanResult> history() {
        return repository.findAll();
    }
}