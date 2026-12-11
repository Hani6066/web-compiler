package com.compiler.ast.java;

/** Base of all Java statements. */
public abstract class JStatement extends JNode {
    protected JStatement(int line) { super(line); }
}
