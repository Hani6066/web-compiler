package com.compiler.ast.html;

/** <!-- comment --> or <!DOCTYPE html> */
public class HComment extends HNode {
    public final boolean doctype;
    public final String text;

    public HComment(int line, boolean doctype, String text) {
        super(line);
        this.doctype = doctype;
        this.text = text;
    }

    @Override public String getLabel() { return doctype ? "Doctype " + text : "Comment"; }
}
