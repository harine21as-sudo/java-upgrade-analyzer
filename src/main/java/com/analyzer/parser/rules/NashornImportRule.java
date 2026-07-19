package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference sheet: Nashorn JavaScript engine (javax.script with Nashorn) -> Deprecated in Java 11.
 * Not removed yet at 11, but flagged since it's on track for removal in Java 17.
 */
public class NashornImportRule implements Rule {

    @Override
    public String getId() { return "NASHORN_DEPRECATED"; }

    @Override
    public String getDescription() {
        return "Detects Nashorn (jdk.nashorn.*) usage, deprecated in Java 11 and removed in Java 17";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("jdk.nashorn")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "LOW",
                        "Nashorn (jdk.nashorn.*) is deprecated as of Java 11 and will be removed in a later version. "
                                + "Not a hard break yet, but flag as future risk.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}