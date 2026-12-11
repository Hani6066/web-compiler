package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JExprStmt extends JStatement {
    public final JExpression expression;

    public JExprStmt(int line, JExpression expression) {
        super(line);
        this.expression = expression;
    }

    @Override public String getLabel() { return "ExpressionStmt"; }
    @Override public List<ASTNode> getChildren() { return children(expression); }
}
