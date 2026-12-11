package com.compiler.ast;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Base class of every node in the Abstract Syntax Tree (AST) of all
 * four languages (Java, HTML, Thymeleaf, CSS).
 * Unlike the parse tree, the AST keeps only meaningful information
 * (no brackets, semicolons, keywords ...).
 */
public abstract class ASTNode {

    protected final int line;

    protected ASTNode(int line) {
        this.line = line;
    }

    public int getLine() {
        return line;
    }

    /** Short description of this node, shown when printing the tree. */
    public abstract String getLabel();

    /** Child nodes (empty for leaves). */
    public List<ASTNode> getChildren() {
        return List.of();
    }

    /** Helper: builds a child list skipping nulls and flattening collections. */
    protected static List<ASTNode> children(Object... items) {
        List<ASTNode> list = new ArrayList<>();
        for (Object item : items) {
            if (item instanceof ASTNode n) {
                list.add(n);
            } else if (item instanceof Collection<?> c) {
                for (Object o : c) {
                    if (o instanceof ASTNode n) list.add(n);
                }
            }
        }
        return list;
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
