package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** *{ expression } : relative to the object chosen by th:object. */
public class TSelectionExpr extends TNode {
    public final TNode inner;

    public TSelectionExpr(int line, TNode inner) {
        super(line);
        this.inner = inner;
    }

    @Override public String getLabel() { return "SelectionExpr *{...}"; }
    @Override public List<ASTNode> getChildren() { return children(inner); }
}
