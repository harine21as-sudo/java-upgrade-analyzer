package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference sheet: javax.transaction.* (JDK-bundled subset) -> removed in Java 11.
 * Import-based - same reliability as your other import rules (high confidence).
 */
public class JtaImportRule implements Rule {

    @Override
    public String getId() { return "JTA_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects javax.transaction.* imports (JDK-bundled JTA subset), removed in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("javax.transaction")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "MEDIUM",
                        "javax.transaction (JDK-bundled JTA subset) was removed in Java 11. "
                                + "If this is a direct JDK import (not from a library like Spring), add jakarta.transaction as a dependency.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}