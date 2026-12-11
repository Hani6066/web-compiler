package com.compiler.ast.java;

import com.compiler.ast.ASTNode;

/** Base of all Java AST nodes. */
public abstract class JNode extends ASTNode {
    protected JNode(int line) { super(line); }
}
