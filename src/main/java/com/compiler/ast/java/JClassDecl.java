package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

/** class or interface declaration. */
public class JClassDecl extends JNode {
    public enum Kind { CLASS, INTERFACE }

    public final Kind kind;
    public final String name;
    public final List<String> modifiers;
    public final List<JAnnotation> annotations;
    public final String superClass;              // may be null
    public final List<String> interfaces;
    public final List<JNode> members = new ArrayList<>();

    public JClassDecl(int line, Kind kind, String name, List<String> modifiers,
                      List<JAnnotation> annotations, String superClass, List<String> interfaces) {
        super(line);
        this.kind = kind;
        this.name = name;
        this.modifiers = modifiers;
        this.annotations = annotations;
        this.superClass = superClass;
        this.interfaces = interfaces;
    }

    public JAnnotation annotation(String simpleName) {
        for (JAnnotation a : annotations) if (a.name.endsWith(simpleName)) return a;
        return null;
    }

    @Override public String getLabel() {
        StringBuilder sb = new StringBuilder(kind == Kind.CLASS ? "ClassDecl " : "InterfaceDecl ");
        sb.append(name);
        if (!modifiers.isEmpty()) sb.append(" modifiers=").append(modifiers);
        if (superClass != null) sb.append(" extends ").append(superClass);
        if (!interfaces.isEmpty()) sb.append(kind == Kind.CLASS ? " implements " : " extends ").append(interfaces);
        return sb.toString();
    }
    @Override public List<ASTNode> getChildren() { return children(annotations, members); }
}
