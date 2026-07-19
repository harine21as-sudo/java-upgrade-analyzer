package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference sheet: Object.finalize() overrides -> deprecated for removal since Java 9.
 * Declaration-based check (looks at method definitions, not calls) - this one is
 * actually MORE reliable than the method-call rules, since overriding finalize()
 * with zero args and no return type is unambiguous.
 */
public class FinalizeMethodRule implements Rule {

    @Override
    public String getId() { return "FINALIZE_DEPRECATED"; }

    @Override
    public String getDescription() {
        return "Detects finalize() method overrides, deprecated for removal since Java 9";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (MethodDeclaration method : cu.findAll(MethodDeclaration.class)) {
            if (method.getNameAsString().equals("finalize") && method.getParameters().isEmpty()) {
                int line = method.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "LOW",
                        "Overriding finalize() is deprecated since Java 9 due to unpredictable GC timing. "
                                + "Consider try-with-resources or java.lang.ref.Cleaner instead.",
                        line, "finalize() method declaration"));
            }
        }
        return findings;
    }
}