package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JForEach extends JStatement {
    public final String varType;
    public final String varName;
    public final JExpression iterable;
    public final JStatement body;

    public JForEach(int line, String varType, String varName, JExpression iterable, JStatement body) {
        super(line);
        this.varType = varType;
        this.varName = varName;
        this.iterable = iterable;
        this.body = body;
    }

    @Override public String getLabel() { return "ForEach " + varName + " : " + varType; }
    @Override public List<ASTNode> getChildren() { return children(iterable, body); }
}
