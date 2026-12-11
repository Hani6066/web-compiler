package com.compiler.ast.thymeleaf;

public class TLiteral extends TNode {
    public final String value;

    public TLiteral(int line, String value) {
        super(line);
        this.value = value;
    }

    @Override public String getLabel() { return "Literal " + value; }
}
