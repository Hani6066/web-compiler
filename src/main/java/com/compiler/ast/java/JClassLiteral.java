package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

/** User.class */
public class JClassLiteral extends JExpression {
    public final JExpression type;

    public JClassLiteral(int line, JExpression type) {
        super(line);
        this.type = type;
    }

    @Override public String getLabel() { return "ClassLiteral .class"; }
    @Override public List<ASTNode> getChildren() { return children(type); }
}
