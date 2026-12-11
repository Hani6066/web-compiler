package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JWhile extends JStatement {
    public final JExpression condition;
    public final JStatement body;

    public JWhile(int line, JExpression condition, JStatement body) {
        super(line);
        this.condition = condition;
        this.body = body;
    }

    @Override public String getLabel() { return "While"; }
    @Override public List<ASTNode> getChildren() { return children(condition, body); }
}
