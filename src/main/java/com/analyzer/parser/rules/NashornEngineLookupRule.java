package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference sheet: ScriptEngineManager().getEngineByName("nashorn") -> deprecated in Java 11.
 * Method-call based (same simplification caveat as ThreadUnsafeMethodRule: name-only match).
 */
public class NashornEngineLookupRule implements Rule {

    @Override
    public String getId() { return "NASHORN_ENGINE_LOOKUP"; }

    @Override
    public String getDescription() {
        return "Detects getEngineByName(\"nashorn\") lookups, deprecated in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            if (call.getNameAsString().equals("getEngineByName")
                    && call.getArguments().toString().toLowerCase().contains("nashorn")) {
                int line = call.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "LOW",
                        "Nashorn script engine lookup found - deprecated as of Java 11.",
                        line, call.toString().trim()));
            }
        }
        return findings;
    }
}