package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** ${ expression } : reads a model / context variable. */
public class TVariableExpr extends TNode {
    public final TNode inner;

    public TVariableExpr(int line, TNode inner) {
        super(line);
        this.inner = inner;
    }

    @Override public String getLabel() { return "VariableExpr ${...}"; }
    @Override public List<ASTNode> getChildren() { return children(inner); }
}
