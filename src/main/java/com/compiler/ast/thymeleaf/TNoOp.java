package com.compiler.ast.thymeleaf;

/** _ : the no-operation token. */
public class TNoOp extends TNode {
    public TNoOp(int line) { super(line); }

    @Override public String getLabel() { return "NoOp _"; }
}
