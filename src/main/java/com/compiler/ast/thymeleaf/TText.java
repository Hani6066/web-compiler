package com.compiler.ast.thymeleaf;

/** Plain text part inside a literal substitution. */
public class TText extends TNode {
    public final String text;

    public TText(int line, String text) {
        super(line);
        this.text = text;
    }

    @Override public String getLabel() { return "Text \"" + text + "\""; }
}
