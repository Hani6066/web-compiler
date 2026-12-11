package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** #{key(args)} : internationalization message. */
public class TMessageExpr extends TNode {
    public final String key;
    public final List<TNode> args;

    public TMessageExpr(int line, String key, List<TNode> args) {
        super(line);
        this.key = key;
        this.args = args;
    }

    @Override public String getLabel() { return "MessageExpr #{" + key + "}"; }
    @Override public List<ASTNode> getChildren() { return children(args); }
}
