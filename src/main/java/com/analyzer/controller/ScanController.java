package com.analyzer.controller;

import com.analyzer.llm.OllamaService;
import com.analyzer.model.ScanResult;
import com.analyzer.model.ScanResultRepository;
import com.analyzer.parser.FileFindings;
import com.analyzer.parser.Finding;
import com.analyzer.parser.RuleEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    private final OllamaService ollamaService;

    public ScanController(ScanResultRepository repository,
                          OllamaService ollamaService) {
        this.repository = repository;
        this.ollamaService = ollamaService;
    }

    @PostMapping("/scan-project")
    public List<FileFindings> scanProject(@RequestParam("file") MultipartFile zipFile)
            throws Exception {

        System.out.println("========== SCAN STARTED ==========");
        System.out.println("Uploaded file: " + zipFile.getOriginalFilename());

        Path tempDir = Files.createTempDirectory("scan-upload-");

        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {
                Path resolvedPath = tempDir.resolve(entry.getName()).normalize();

                if (!resolvedPath.startsWith(tempDir)) {
                    continue;
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(resolvedPath);
                } else {
                    Files.createDirectories(resolvedPath.getParent());
                    Files.copy(zis, resolvedPath, StandardCopyOption.REPLACE_EXISTING);
                }

                zis.closeEntry();
            }
        }

        System.out.println("ZIP extracted successfully.");
        System.out.println("Temporary directory: " + tempDir);

        // Configure JavaParser Symbol Solver
        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver());

        // Auto-detect all Java source roots
        try (var rootPaths = Files.walk(tempDir)) {
            rootPaths.filter(Files::isDirectory)
                    .filter(path -> path.getFileName() != null
                            && path.getFileName().toString().equals("java"))
                    .forEach(javaRoot ->
                            typeSolver.add(new JavaParserTypeSolver(javaRoot)));
        }

        // Fallback
        typeSolver.add(new JavaParserTypeSolver(tempDir));

        StaticJavaParser.getConfiguration()
                .setSymbolResolver(new JavaSymbolSolver(typeSolver));

        List<FileFindings> allFileResults = new ArrayList<>();

        System.out.println("Searching for Java files...");

        List<Path> javaFiles;

        try (var paths = Files.walk(tempDir)) {

            javaFiles = paths
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();

            System.out.println("----------------------------------");
            System.out.println("Total Java files found: " + javaFiles.size());
            System.out.println("----------------------------------");

            for (Path javaFile : javaFiles) {

                System.out.println();
                System.out.println("Scanning file: " + javaFile);

                try {

                    CompilationUnit cu = StaticJavaParser.parse(javaFile);
                    List<Finding> findings = ruleEngine.analyze(cu);

                    System.out.println(
                            "Findings in "
                                    + javaFile.getFileName()
                                    + ": "
                                    + findings.size()
                    );

                    // ================================
                    // Generate AI explanation
                    // ================================
                    for (Finding finding : findings) {
                        String explanation = ollamaService.explain(
                                finding.getRuleId(),
                                finding.getSeverity(),
                                finding.getMessage(),
                                finding.getSnippet()
                        );
                        finding.setAiExplanation(explanation);
                    }

                    if (!findings.isEmpty()) {
                        System.out.println("Added to results.");
                        String relativePath = tempDir.relativize(javaFile).toString();
                        allFileResults.add(new FileFindings(relativePath, findings));
                    }

                } catch (Exception parseError) {

                    System.out.println("Processing failed for: " + javaFile);
                    parseError.printStackTrace();

                    String relativePath = tempDir.relativize(javaFile).toString();

                    allFileResults.add(
                            new FileFindings(
                                    relativePath,
                                    List.of(
                                            new Finding(
                                                    "PROCESSING_ERROR",
                                                    "LOW",
                                                    "Error processing this file: "
                                                            + parseError.getMessage(),
                                                    -1,
                                                    ""
                                            )
                                    )
                            )
                    );
                }
            }
        }

        int totalIssues = allFileResults.stream()
                .mapToInt(FileFindings::getIssueCount)
                .sum();

        System.out.println();
        System.out.println("========== SCAN SUMMARY ==========");
        System.out.println("Files scanned : " + javaFiles.size());
        System.out.println("Files with issues : " + allFileResults.size());
        System.out.println("Total issues : " + totalIssues);
        System.out.println("==================================");

        // Clean up temporary files
        Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(path -> path.toFile().delete());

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