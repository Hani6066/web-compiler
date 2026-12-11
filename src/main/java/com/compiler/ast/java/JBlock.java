package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JBlock extends JStatement {
    public final List<JStatement> statements;

    public JBlock(int line, List<JStatement> statements) {
        super(line);
        this.statements = statements;
    }

    @Override public String getLabel() { return "Block"; }
    @Override public List<ASTNode> getChildren() { return children(statements); }
}
