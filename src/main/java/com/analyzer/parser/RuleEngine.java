package com.analyzer.parser;

import com.analyzer.parser.rules.*;
import com.github.javaparser.ast.CompilationUnit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RuleEngine {
    private final List<Rule> rules;

    public RuleEngine() {
        this.rules = Arrays.asList(
                new JaxbImportRule(),
                new JaxWsImportRule(),
                new ActivationImportRule(),
                new CorbaImportRule(),
                new SunMiscInternalApiRule(),
                new ThreadUnsafeMethodRule(),
                new BoxedConstructorRule(),
                new SecurityManagerMethodRule(),
                new AppleApiImportRule(),
                new NashornImportRule(),
                new NashornEngineLookupRule(),
                new FinalizeMethodRule(),
                new JtaImportRule()
        );
    }

    public List<Finding> analyze(CompilationUnit cu) {
        List<Finding> allFindings = new ArrayList<>();
        for (Rule rule : rules) {
            allFindings.addAll(rule.check(cu));
        }
        return allFindings;
    }

    public List<Rule> getRules() { return rules; }
}