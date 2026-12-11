package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JFor extends JStatement {
    public final List<JNode> init;
    public final JExpression condition;
    public final List<JExpression> update;
    public final JStatement body;

    public JFor(int line, List<JNode> init, JExpression condition, List<JExpression> update, JStatement body) {
        super(line);
        this.init = init;
        this.condition = condition;
        this.update = update;
        this.body = body;
    }

    @Override public String getLabel() { return "For"; }
    @Override public List<ASTNode> getChildren() { return children(init, condition, update, body); }
}
