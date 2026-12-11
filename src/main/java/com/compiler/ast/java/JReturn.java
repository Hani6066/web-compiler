package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JReturn extends JStatement {
    public final JExpression value;

    public JReturn(int line, JExpression value) {
        super(line);
        this.value = value;
    }

    @Override public String getLabel() { return "Return"; }
    @Override public List<ASTNode> getChildren() { return children(value); }
}
