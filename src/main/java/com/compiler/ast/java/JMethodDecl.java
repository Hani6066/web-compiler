package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

/** Method or constructor declaration. */
public class JMethodDecl extends JNode {
    public final boolean constructor;
    public final List<String> modifiers;
    public final List<JAnnotation> annotations;
    public final String returnType;            // null for constructors
    public final String name;
    public final List<JParam> params;
    public final List<String> throwsList;
    public final JBlock body;                  // null for abstract / interface methods

    public JMethodDecl(int line, boolean constructor, List<String> modifiers, List<JAnnotation> annotations,
                       String returnType, String name, List<JParam> params,
                       List<String> throwsList, JBlock body) {
        super(line);
        this.constructor = constructor;
        this.modifiers = modifiers;
        this.annotations = annotations;
        this.returnType = returnType;
        this.name = name;
        this.params = params;
        this.throwsList = throwsList;
        this.body = body;
    }

    public JAnnotation annotation(String simpleName) {
        for (JAnnotation a : annotations) if (a.name.endsWith(simpleName)) return a;
        return null;
    }

    public String signature() {
        StringBuilder sb = new StringBuilder(name).append('(');
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(params.get(i).type);
        }
        return sb.append(')').toString();
    }

    @Override public String getLabel() {
        return (constructor ? "ConstructorDecl " : "MethodDecl ") + signature()
                + (constructor ? "" : " : " + returnType)
                + (modifiers.isEmpty() ? "" : " modifiers=" + modifiers);
    }
    @Override public List<ASTNode> getChildren() { return children(annotations, params, body); }
}
