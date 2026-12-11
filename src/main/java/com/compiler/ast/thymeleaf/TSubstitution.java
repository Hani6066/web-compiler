package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** |Hello, ${name}!| */
public class TSubstitution extends TNode {
    public final List<TNode> parts;

    public TSubstitution(int line, List<TNode> parts) {
        super(line);
        this.parts = parts;
    }

    @Override public String getLabel() { return "LiteralSubstitution |...|"; }
    @Override public List<ASTNode> getChildren() { return children(parts); }
}
