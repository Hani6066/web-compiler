package com.compiler.ast.html;

import com.compiler.ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class HElement extends HNode {
    public final String tag;
    public final boolean selfClosing;
    public final List<HAttribute> attributes;
    public final List<HNode> children = new ArrayList<>();

    public HElement(int line, String tag, boolean selfClosing, List<HAttribute> attributes) {
        super(line);
        this.tag = tag;
        this.selfClosing = selfClosing;
        this.attributes = attributes;
    }

    public HAttribute attribute(String name) {
        for (HAttribute a : attributes) if (a.name.equalsIgnoreCase(name)) return a;
        return null;
    }

    @Override public String getLabel() { return "Element <" + tag + ">" + (selfClosing ? " (void)" : ""); }
    @Override public List<ASTNode> getChildren() { return children(attributes, children); }
}
