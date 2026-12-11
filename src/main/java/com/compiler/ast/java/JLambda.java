package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JLambda extends JExpression {
    public final List<String> params;
    public final JNode body;     // JExpression or JBlock

    public JLambda(int line, List<String> params, JNode body) {
        super(line);
        this.params = params;
        this.body = body;
    }

    @Override public String getLabel() { return "Lambda " + params + " ->"; }
    @Override public List<ASTNode> getChildren() { return children(body); }
}
