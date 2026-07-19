package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

public class ActivationImportRule implements Rule {
    @Override
    public String getId() { return "JAF_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects javax.activation (JAF) imports, removed from the JDK in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("javax.activation")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "MEDIUM",
                        "The Java Activation Framework was removed from the JDK in Java 11.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}