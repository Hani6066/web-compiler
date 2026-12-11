package com.compiler.ast.html;

import com.compiler.ast.ASTNode;

/** Base of all HTML AST nodes. */
public abstract class HNode extends ASTNode {
    protected HNode(int line) { super(line); }
}
