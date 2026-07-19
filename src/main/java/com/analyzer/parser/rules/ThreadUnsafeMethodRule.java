package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.types.ResolvedType;

import java.util.ArrayList;
import java.util.List;

public class ThreadUnsafeMethodRule implements Rule {

    @Override
    public String getId() { return "THREAD_UNSAFE_METHOD"; }

    @Override
    public String getDescription() {
        return "Detects calls to Thread.stop()/destroy(), removed or unsafe in Java 11 (type-resolved)";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();

        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            String methodName = call.getNameAsString();
            boolean nameMatches = (methodName.equals("destroy") && call.getArguments().isEmpty())
                    || (methodName.equals("stop") && call.getArguments().size() == 1);

            if (!nameMatches) {
                continue;
            }

            if (!isCalledOnType(call, "java.lang.Thread")) {
                continue; // name matches, but it's not actually a Thread - skip, avoid false positive
            }

            int line = call.getBegin().map(p -> p.line).orElse(-1);
            String message = methodName.equals("destroy")
                    ? "Thread.destroy() was removed in Java 11."
                    : "Thread.stop(Throwable) was removed in Java 11.";
            findings.add(new Finding(getId(), "MEDIUM", message, line, call.toString().trim()));
        }
        return findings;
    }

    /** Returns true if the call's scope resolves to the given fully-qualified type name.
     *  If resolution fails, defaults to true (flag it anyway rather than silently miss a real issue). */
    private boolean isCalledOnType(MethodCallExpr call, String fullyQualifiedTypeName) {
        try {
            if (call.getScope().isPresent()) {
                ResolvedType scopeType = call.getScope().get().calculateResolvedType();
                return scopeType.describe().equals(fullyQualifiedTypeName);
            }
        } catch (UnsolvedSymbolException | UnsupportedOperationException e) {
            return true; // could not resolve - fail safe by keeping the flag
        }
        return true;
    }
}