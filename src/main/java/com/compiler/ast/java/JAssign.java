package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JAssign extends JExpression {
    public final String operator;
    public final JExpression target;
    public final JExpression value;

    public JAssign(int line, String operator, JExpression target, JExpression value) {
        super(line);
        this.operator = operator;
        this.target = target;
        this.value = value;
    }

    @Override public String getLabel() { return "Assign " + operator; }
    @Override public List<ASTNode> getChildren() { return children(target, value); }
}
