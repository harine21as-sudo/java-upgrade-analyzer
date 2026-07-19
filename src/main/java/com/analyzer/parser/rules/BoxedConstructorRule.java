package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.ObjectCreationExpr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BoxedConstructorRule implements Rule {
    private static final List<String> BOXED_TYPES = Arrays.asList(
            "Integer", "Long", "Short", "Byte", "Boolean", "Character", "Float", "Double");

    @Override
    public String getId() { return "DEPRECATED_BOXED_CONSTRUCTOR"; }

    @Override
    public String getDescription() {
        return "Detects deprecated boxed-type constructors (new Integer(), new Boolean(), etc.)";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ObjectCreationExpr expr : cu.findAll(ObjectCreationExpr.class)) {
            String typeName = expr.getType().getNameAsString();
            if (BOXED_TYPES.contains(typeName)) {
                int line = expr.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "LOW",
                        "Boxed-type constructor 'new " + typeName + "(...)' is deprecated since Java 9.",
                        line, expr.toString().trim()));
            }
        }
        return findings;
    }
}