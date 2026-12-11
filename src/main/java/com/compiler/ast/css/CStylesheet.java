package com.compiler.ast.css;

import com.compiler.ast.ASTNode;
import java.util.List;

public class CStylesheet extends CNode {
    public final String fileName;
    public final List<CNode> statements;

    public CStylesheet(int line, String fileName, List<CNode> statements) {
        super(line);
        this.fileName = fileName;
        this.statements = statements;
    }

    @Override public String getLabel() { return "Stylesheet '" + fileName + "'"; }
    @Override public List<ASTNode> getChildren() { return children(statements); }
}
