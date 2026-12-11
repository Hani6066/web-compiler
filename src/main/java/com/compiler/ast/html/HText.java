package com.compiler.ast.html;

import com.compiler.ast.ASTNode;
import com.compiler.ast.thymeleaf.TNode;
import java.util.List;

/** Text content; may contain Thymeleaf inlining [[${...}]] or [(${...})]. */
public class HText extends HNode {
    public final String text;
    public final List<TNode> inlineExpressions;

    public HText(int line, String text, List<TNode> inlineExpressions) {
        super(line);
        this.text = text;
        this.inlineExpressions = inlineExpressions;
    }

    @Override public String getLabel() {
        String t = text.length() > 40 ? text.substring(0, 37) + "..." : text;
        return "Text \"" + t + "\"";
    }
    @Override public List<ASTNode> getChildren() { return children(inlineExpressions); }
}
