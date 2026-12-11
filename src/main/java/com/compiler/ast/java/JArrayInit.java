package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

/** { a, b, c } as used in annotation values: @RequestMapping({"/a", "/b"}) */
public class JArrayInit extends JExpression {
    public final List<JExpression> elements;

    public JArrayInit(int line, List<JExpression> elements) {
        super(line);
        this.elements = elements;
    }

    @Override public String getLabel() { return "ArrayInit {" + elements.size() + " elements}"; }
    @Override public List<ASTNode> getChildren() { return children(elements); }
}
