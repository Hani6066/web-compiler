package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JBinary extends JExpression {
    public final String operator;
    public final JExpression left;
    public final JExpression right;

    public JBinary(int line, String operator, JExpression left, JExpression right) {
        super(line);
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override public String getLabel() { return "BinaryOp " + operator; }
    @Override public List<ASTNode> getChildren() { return children(left, right); }
}
