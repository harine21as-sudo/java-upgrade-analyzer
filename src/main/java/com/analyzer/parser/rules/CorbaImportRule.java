package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

public class CorbaImportRule implements Rule {
    @Override
    public String getId() { return "CORBA_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects CORBA (org.omg) imports, removed from the JDK in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("org.omg") || name.startsWith("javax.rmi.CORBA")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "MEDIUM",
                        "CORBA (java.corba module) was removed from the JDK in Java 11.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}