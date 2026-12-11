package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JInstanceOf extends JExpression {
    public final JExpression expression;
    public final String type;

    public JInstanceOf(int line, JExpression expression, String type) {
        super(line);
        this.expression = expression;
        this.type = type;
    }

    @Override public String getLabel() { return "InstanceOf " + type; }
    @Override public List<ASTNode> getChildren() { return children(expression); }
}
