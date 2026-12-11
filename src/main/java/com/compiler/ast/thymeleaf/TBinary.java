package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

public class TBinary extends TNode {
    public final String operator;
    public final TNode left;
    public final TNode right;

    public TBinary(int line, String operator, TNode left, TNode right) {
        super(line);
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override public String getLabel() { return "BinaryOp " + operator; }
    @Override public List<ASTNode> getChildren() { return children(left, right); }
}
