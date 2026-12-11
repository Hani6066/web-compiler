package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @Name or @Name("value") or @Name(key = value, ...) */
public class JAnnotation extends JNode {
    public final String name;
    /** element name -> value ("value" is used for the single-value form) */
    public final Map<String, JExpression> arguments = new LinkedHashMap<>();

    public JAnnotation(int line, String name) {
        super(line);
        this.name = name;
    }

    /** Returns the string literal of an element (or null). */
    public String stringArg(String key) {
        JExpression e = arguments.get(key);
        if (e instanceof JLiteral lit && lit.kind == JLiteral.Kind.STRING) return lit.unquoted();
        return null;
    }

    @Override public String getLabel() {
        StringBuilder sb = new StringBuilder("Annotation @" + name);
        if (!arguments.isEmpty()) sb.append(" args=").append(arguments.keySet());
        return sb.toString();
    }
    @Override public List<ASTNode> getChildren() { return children(arguments.values()); }
}
