package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** One assignment of th:with="name=expr" */
public class TAssignment extends TNode {
    public final String name;
    public final TNode value;

    public TAssignment(int line, String name, TNode value) {
        super(line);
        this.name = name;
        this.value = value;
    }

    @Override public String getLabel() { return "Assignment " + name + " ="; }
    @Override public List<ASTNode> getChildren() { return children(value); }
}
