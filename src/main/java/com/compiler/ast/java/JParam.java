package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JParam extends JNode {
    public final List<JAnnotation> annotations;
    public final String type;
    public final String name;

    public JParam(int line, List<JAnnotation> annotations, String type, String name) {
        super(line);
        this.annotations = annotations;
        this.type = type;
        this.name = name;
    }

    @Override public String getLabel() { return "Param " + name + " : " + type; }
    @Override public List<ASTNode> getChildren() { return children(annotations); }
}
