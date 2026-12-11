package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** cond ? a : b   or   cond ? a   or   a ?: b (elvis) */
public class TConditional extends TNode {
    public final boolean elvis;
    public final TNode condition;
    public final TNode whenTrue;
    public final TNode whenFalse;   // may be null

    public TConditional(int line, boolean elvis, TNode condition, TNode whenTrue, TNode whenFalse) {
        super(line);
        this.elvis = elvis;
        this.condition = condition;
        this.whenTrue = whenTrue;
        this.whenFalse = whenFalse;
    }

    @Override public String getLabel() { return elvis ? "Elvis ?:" : "Conditional ? :"; }
    @Override public List<ASTNode> getChildren() { return children(condition, whenTrue, whenFalse); }
}
