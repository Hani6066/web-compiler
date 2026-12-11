package com.compiler.ast.java;

/** break; continue; or empty ; */
public class JSimpleStmt extends JStatement {
    public final String keyword;

    public JSimpleStmt(int line, String keyword) {
        super(line);
        this.keyword = keyword;
    }

    @Override public String getLabel() { return "Statement " + keyword; }
}
