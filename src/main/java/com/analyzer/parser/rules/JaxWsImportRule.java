package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

public class JaxWsImportRule implements Rule {
    @Override
    public String getId() { return "JAXWS_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects javax.xml.ws (JAX-WS) imports, removed from the JDK in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("javax.xml.ws") || name.startsWith("javax.jws")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "HIGH",
                        "JAX-WS (javax.xml.ws / javax.jws) was removed from the JDK in Java 11.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}