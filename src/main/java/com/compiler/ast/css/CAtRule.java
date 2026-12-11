package com.compiler.ast.css;

import com.compiler.ast.ASTNode;
import java.util.List;

/** @media / @import / @font-face / @keyframes ... */
public class CAtRule extends CNode {
    public final String name;
    public final String prelude;
    public final List<CNode> body;    // nested rules or declarations

    public CAtRule(int line, String name, String prelude, List<CNode> body) {
        super(line);
        this.name = name;
        this.prelude = prelude;
        this.body = body;
    }

    @Override public String getLabel() { return "AtRule " + name + (prelude.isEmpty() ? "" : " " + prelude); }
    @Override public List<ASTNode> getChildren() { return children(body); }
}
