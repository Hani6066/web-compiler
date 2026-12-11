package com.compiler.ast.html;

import com.compiler.ast.ASTNode;
import java.util.List;

public class HDocument extends HNode {
    public final String fileName;
    public final List<HNode> nodes;

    public HDocument(int line, String fileName, List<HNode> nodes) {
        super(line);
        this.fileName = fileName;
        this.nodes = nodes;
    }

    @Override public String getLabel() { return "HtmlTemplate '" + fileName + "'"; }
    @Override public List<ASTNode> getChildren() { return children(nodes); }
}
