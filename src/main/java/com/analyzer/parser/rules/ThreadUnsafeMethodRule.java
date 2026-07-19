package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;

import java.util.ArrayList;
import java.util.List;

public class ThreadUnsafeMethodRule implements Rule {
    @Override
    public String getId() { return "THREAD_UNSAFE_METHOD"; }

    @Override
    public String getDescription() {
        return "Detects calls to Thread.stop()/destroy(), removed or unsafe in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            String methodName = call.getNameAsString();
            if (methodName.equals("destroy") && call.getArguments().isEmpty()) {
                addFinding(findings, call, "Thread.destroy() was removed in Java 11.");
            } else if (methodName.equals("stop") && call.getArguments().size() == 1) {
                addFinding(findings, call, "Thread.stop(Throwable) was removed in Java 11.");
            }
        }
        return findings;
    }

    private void addFinding(List<Finding> findings, MethodCallExpr call, String message) {
        int line = call.getBegin().map(p -> p.line).orElse(-1);
        findings.add(new Finding(getId(), "MEDIUM", message, line, call.toString().trim()));
    }
}