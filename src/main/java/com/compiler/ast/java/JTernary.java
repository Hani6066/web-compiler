package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JTernary extends JExpression {
    public final JExpression condition;
    public final JExpression whenTrue;
    public final JExpression whenFalse;

    public JTernary(int line, JExpression condition, JExpression whenTrue, JExpression whenFalse) {
        super(line);
        this.condition = condition;
        this.whenTrue = whenTrue;
        this.whenFalse = whenFalse;
    }

    @Override public String getLabel() { return "Ternary ?:"; }
    @Override public List<ASTNode> getChildren() { return children(condition, whenTrue, whenFalse); }
}
