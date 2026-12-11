package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;

/** Base of all Thymeleaf expression AST nodes. */
public abstract class TNode extends ASTNode {
    protected TNode(int line) { super(line); }
}
