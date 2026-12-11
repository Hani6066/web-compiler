package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

public class TUnary extends TNode {
    public final String operator;
    public final TNode operand;

    public TUnary(int line, String operator, TNode operand) {
        super(line);
        this.operator = operator;
        this.operand = operand;
    }

    @Override public String getLabel() { return "UnaryOp " + operator; }
    @Override public List<ASTNode> getChildren() { return children(operand); }
}
