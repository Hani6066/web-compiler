package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JFieldAccess extends JExpression {
    public final JExpression target;
    public final String name;

    public JFieldAccess(int line, JExpression target, String name) {
        super(line);
        this.target = target;
        this.name = name;
    }

    @Override public String getLabel() { return "FieldAccess ." + name; }
    @Override public List<ASTNode> getChildren() { return children(target); }
}
