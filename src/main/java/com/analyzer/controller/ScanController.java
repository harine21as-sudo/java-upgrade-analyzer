package com.analyzer.controller;

import com.analyzer.parser.Finding;
import com.analyzer.parser.RuleEngine;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScanController {

    private final RuleEngine ruleEngine = new RuleEngine();

    @PostMapping("/scan")
    public List<Finding> scan(@RequestBody String sourceCode) {
        CompilationUnit cu = StaticJavaParser.parse(sourceCode);
        return ruleEngine.analyze(cu);
    }
}