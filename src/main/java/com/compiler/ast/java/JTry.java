package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JTry extends JStatement {
    public final JBlock body;
    public final List<JCatch> catches;
    public final JBlock finallyBlock;

    public JTry(int line, JBlock body, List<JCatch> catches, JBlock finallyBlock) {
        super(line);
        this.body = body;
        this.catches = catches;
        this.finallyBlock = finallyBlock;
    }

    @Override public String getLabel() { return "Try"; }
    @Override public List<ASTNode> getChildren() { return children(body, catches, finallyBlock); }
}
