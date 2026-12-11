package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JLocalVarDecl extends JStatement {
    public final String type;
    public final String name;
    public final JExpression initializer;

    public JLocalVarDecl(int line, String type, String name, JExpression initializer) {
        super(line);
        this.type = type;
        this.name = name;
        this.initializer = initializer;
    }

    @Override public String getLabel() { return "LocalVarDecl " + name + " : " + type; }
    @Override public List<ASTNode> getChildren() { return children(initializer); }
}
