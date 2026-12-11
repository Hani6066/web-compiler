package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JThrow extends JStatement {
    public final JExpression value;

    public JThrow(int line, JExpression value) {
        super(line);
        this.value = value;
    }

    @Override public String getLabel() { return "Throw"; }
    @Override public List<ASTNode> getChildren() { return children(value); }
}
