package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JArrayAccess extends JExpression {
    public final JExpression array;
    public final JExpression index;

    public JArrayAccess(int line, JExpression array, JExpression index) {
        super(line);
        this.array = array;
        this.index = index;
    }

    @Override public String getLabel() { return "ArrayAccess []"; }
    @Override public List<ASTNode> getChildren() { return children(array, index); }
}
