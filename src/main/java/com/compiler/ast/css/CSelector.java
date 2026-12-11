package com.compiler.ast.css;

import com.compiler.ast.ASTNode;
import java.util.List;

/** A complex selector such as  nav ul > li.active:hover */
public class CSelector extends CNode {
    public final String text;
    public final List<CSimpleSelector> parts;

    public CSelector(int line, String text, List<CSimpleSelector> parts) {
        super(line);
        this.text = text;
        this.parts = parts;
    }

    @Override public String getLabel() { return "Selector \"" + text + "\""; }
    @Override public List<ASTNode> getChildren() { return children(parts); }
}
