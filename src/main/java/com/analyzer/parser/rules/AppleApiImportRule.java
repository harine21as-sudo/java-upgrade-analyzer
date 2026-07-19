package com.analyzer.parser.rules;

import com.analyzer.parser.Finding;
import com.analyzer.parser.Rule;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference sheet: com.apple.eawt.*, com.apple.eio.*, com.apple.concurrent.*,
 * apple.applescript.* -> removed or inaccessible starting Java 9/11.
 */
public class AppleApiImportRule implements Rule {

    @Override
    public String getId() { return "APPLE_API_REMOVED"; }

    @Override
    public String getDescription() {
        return "Detects macOS-specific com.apple.* / apple.* imports, removed or inaccessible in Java 11";
    }

    @Override
    public List<Finding> check(CompilationUnit cu) {
        List<Finding> findings = new ArrayList<>();
        for (ImportDeclaration imp : cu.findAll(ImportDeclaration.class)) {
            String name = imp.getNameAsString();
            if (name.startsWith("com.apple.") || name.startsWith("apple.")) {
                int line = imp.getBegin().map(p -> p.line).orElse(-1);
                findings.add(new Finding(getId(), "MEDIUM",
                        "macOS-specific API '" + name + "' was removed or made inaccessible starting Java 9/11. "
                                + "Use java.awt.Desktop for cross-platform equivalents where possible.",
                        line, imp.toString().trim()));
            }
        }
        return findings;
    }
}