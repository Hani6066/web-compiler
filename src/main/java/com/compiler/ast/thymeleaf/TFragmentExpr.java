package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** ~{template :: selector(args)} : reference to a fragment. */
public class TFragmentExpr extends TNode {
    public final String template;
    public final String selector;       // may be null (whole template)
    public final List<TNode> args;

    public TFragmentExpr(int line, String template, String selector, List<TNode> args) {
        super(line);
        this.template = template;
        this.selector = selector;
        this.args = args;
    }

    @Override public String getLabel() {
        return "FragmentExpr ~{" + template + (selector != null ? " :: " + selector : "") + "}";
    }
    @Override public List<ASTNode> getChildren() { return children(args); }
}
