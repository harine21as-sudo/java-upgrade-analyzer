package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

public class SunMiscInternalApiRule implements Rule {
    @Override
    public String getId() { return "SUN_MISC_INTERNAL_API"; }

    @Override
    public String getDescription() {
        return "Detects sun.misc.* internal API usage, restricted/removed since Java 9";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("sun.misc") || name.startsWith("sun.reflect")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                String advice = name.contains("BASE64")
                        ? "sun.misc.BASE64Encoder/Decoder were removed in Java 9. Use java.util.Base64."
                        : "sun.* internal APIs are unsupported and restricted starting Java 9.";
                findings.add(new Finding(getId(), "HIGH", advice, line, imp.toString().trim()));
            }
        }
        return findings;
    }
}