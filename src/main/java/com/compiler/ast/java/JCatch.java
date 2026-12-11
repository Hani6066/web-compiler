package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JCatch extends JNode {
    public final List<String> types;
    public final String name;
    public final JBlock body;

    public JCatch(int line, List<String> types, String name, JBlock body) {
        super(line);
        this.types = types;
        this.name = name;
        this.body = body;
    }

    @Override public String getLabel() { return "Catch " + name + " : " + String.join(" | ", types); }
    @Override public List<ASTNode> getChildren() { return children(body); }
}
