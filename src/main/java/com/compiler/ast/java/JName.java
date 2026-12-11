package com.compiler.ast.java;

/** A simple identifier: variable / class name / this / super. */
public class JName extends JExpression {
    public final String name;

    public JName(int line, String name) {
        super(line);
        this.name = name;
    }

    @Override public String getLabel() { return "Name " + name; }
}
