package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;

import java.util.ArrayList;
import java.util.List;

public class NashornEngineLookupRule implements Rule {

    @Override
    public String getId() {
        return "NASHORN_ENGINE_LOOKUP";
    }

    @Override
    public String getDescription() {
        return "Detects Nashorn ScriptEngine lookups (nashorn, JavaScript, js, ECMAScript)";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {

        List<Finding> findings = new ArrayList<>();

        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {

            if (!call.getNameAsString().equals("getEngineByName")) {
                continue;
            }

            if (call.getArguments().isEmpty()) {
                continue;
            }

            String engineName = null;

            if (call.getArgument(0).isStringLiteralExpr()) {

                engineName = call.getArgument(0)
                        .asStringLiteralExpr()
                        .getValue()
                        .toLowerCase();
            } else if (call.getArgument(0).isNameExpr()) {

                engineName = resolveVariableValue(call);
            }

            if (engineName != null &&
                    (engineName.equals("nashorn")
                            || engineName.equals("javascript")
                            || engineName.equals("js")
                            || engineName.equals("ecmascript"))) {

                int line = call.getBegin().map(p -> p.line).orElse(-1);

                findings.add(new Finding(
                        getId(),
                        "LOW",
                        "ScriptEngine lookup for '" + engineName
                                + "' detected. Nashorn was deprecated in Java 11 "
                                + "and removed in later Java versions.",
                        line,
                        call.toString().trim()
                ));
            }
        }

        return findings;
    }

    private String resolveVariableValue(MethodCallExpr call) {

        String variableName = call.getArgument(0)
                .asNameExpr()
                .getNameAsString();

        MethodDeclaration method = call.findAncestor(MethodDeclaration.class)
                .orElse(null);

        if (method == null) {
            return null;
        }

        for (VariableDeclarationExpr declaration :
                method.findAll(VariableDeclarationExpr.class)) {

            for (var variable : declaration.getVariables()) {

                if (!variable.getNameAsString().equals(variableName)) {
                    continue;
                }

                if (variable.getInitializer().isPresent()
                        && variable.getInitializer().get().isStringLiteralExpr()) {

                    return variable.getInitializer()
                            .get()
                            .asStringLiteralExpr()
                            .getValue()
                            .toLowerCase();
                }
            }
        }

        return null;
    }
}