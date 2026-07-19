package com.analyzer.parser;

import com.github.javaparser.ast.CompilationUnit;
import java.util.List;

public interface Rule {
    String getId();
    String getDescription();
    List<Finding> check(CompilationUnit cu);
}