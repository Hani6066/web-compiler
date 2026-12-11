package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JUnary extends JExpression {
    public final String operator;
    public final JExpression operand;
    public final boolean postfix;

    public JUnary(int line, String operator, JExpression operand, boolean postfix) {
        super(line);
        this.operator = operator;
        this.operand = operand;
        this.postfix = postfix;
    }

    @Override public String getLabel() { return (postfix ? "PostfixOp " : "UnaryOp ") + operator; }
    @Override public List<ASTNode> getChildren() { return children(operand); }
}
