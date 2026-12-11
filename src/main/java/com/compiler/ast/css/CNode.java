package com.compiler.ast.css;

import com.compiler.ast.ASTNode;

/** Base of all CSS AST nodes. */
public abstract class CNode extends ASTNode {
    protected CNode(int line) { super(line); }
}
