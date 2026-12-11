package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JFieldDecl extends JNode {
    public final List<String> modifiers;
    public final List<JAnnotation> annotations;
    public final String type;
    public final String name;
    public final JExpression initializer;   // may be null

    public JFieldDecl(int line, List<String> modifiers, List<JAnnotation> annotations,
                      String type, String name, JExpression initializer) {
        super(line);
        this.modifiers = modifiers;
        this.annotations = annotations;
        this.type = type;
        this.name = name;
        this.initializer = initializer;
    }

    @Override public String getLabel() {
        return "FieldDecl " + name + " : " + type + (modifiers.isEmpty() ? "" : " modifiers=" + modifiers);
    }
    @Override public List<ASTNode> getChildren() { return children(annotations, initializer); }
}
