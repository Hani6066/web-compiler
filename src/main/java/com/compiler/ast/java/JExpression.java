package com.compiler.ast.java;

/** Base of all Java expressions. */
public abstract class JExpression extends JNode {
    protected JExpression(int line) { super(line); }
}
