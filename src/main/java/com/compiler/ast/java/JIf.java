package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JIf extends JStatement {
    public final JExpression condition;
    public final JStatement thenStmt;
    public final JStatement elseStmt;

    public JIf(int line, JExpression condition, JStatement thenStmt, JStatement elseStmt) {
        super(line);
        this.condition = condition;
        this.thenStmt = thenStmt;
        this.elseStmt = elseStmt;
    }

    @Override public String getLabel() { return "If" + (elseStmt != null ? "-Else" : ""); }
    @Override public List<ASTNode> getChildren() { return children(condition, thenStmt, elseStmt); }
}
