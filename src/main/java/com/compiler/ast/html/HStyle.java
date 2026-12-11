package com.compiler.ast.html;

import com.compiler.ast.ASTNode;
import com.compiler.ast.css.CStylesheet;
import java.util.List;

/** <style> ... </style> ; its body is parsed by the CSS parser. */
public class HStyle extends HNode {
    public final CStylesheet stylesheet;

    public HStyle(int line, CStylesheet stylesheet) {
        super(line);
        this.stylesheet = stylesheet;
    }

    @Override public String getLabel() { return "Element <style>"; }
    @Override public List<ASTNode> getChildren() { return children(stylesheet); }
}
