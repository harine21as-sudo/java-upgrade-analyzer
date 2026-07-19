package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.types.ResolvedType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SecurityManagerMethodRule implements Rule {

    private static final List<String> REMOVED_METHODS = Arrays.asList(
            "checkAwtEventQueueAccess",
            "checkMemberAccess",
            "checkSystemClipboardAccess",
            "checkTopLevelWindow"
    );

    @Override
    public String getId() { return "SECURITY_MANAGER_METHOD_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects calls to SecurityManager methods removed in Java 11 (type-resolved)";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();

        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            String methodName = call.getNameAsString();
            if (!REMOVED_METHODS.contains(methodName)) {
                continue;
            }

            if (!isCalledOnType(call, "java.lang.SecurityManager")) {
                continue; // name matches, but not actually a SecurityManager - skip
            }

            int line = call.getBegin().map(p -> p.line).orElse(-1);
            findings.add(new Finding(getId(), "MEDIUM",
                    "SecurityManager." + methodName + "() was removed in Java 11.",
                    line, call.toString().trim()));
        }
        return findings;
    }

    private boolean isCalledOnType(MethodCallExpr call, String fullyQualifiedTypeName) {
        try {
            if (call.getScope().isPresent()) {
                ResolvedType scopeType = call.getScope().get().calculateResolvedType();
                return scopeType.describe().equals(fullyQualifiedTypeName);
            }
        } catch (UnsolvedSymbolException | UnsupportedOperationException e) {
            return true;
        }
        return true;
    }
}