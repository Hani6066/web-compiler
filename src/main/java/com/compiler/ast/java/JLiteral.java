package com.compiler.ast.java;

public class JLiteral extends JExpression {
    public enum Kind { INT, FLOAT, STRING, CHAR, BOOLEAN, NULL }

    public final Kind kind;
    public final String value;

    public JLiteral(int line, Kind kind, String value) {
        super(line);
        this.kind = kind;
        this.value = value;
    }

    /** "abc" -> abc */
    public String unquoted() {
        if (kind == Kind.STRING || kind == Kind.CHAR) return value.substring(1, value.length() - 1);
        return value;
    }

    @Override public String getLabel() { return "Literal(" + kind + ") " + value; }
}
