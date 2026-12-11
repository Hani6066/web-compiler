package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

public class JMethodCall extends JExpression {
    public final JExpression target;   // null for unqualified calls: foo(x)
    public final String name;
    public final List<JExpression> args;

    public JMethodCall(int line, JExpression target, String name, List<JExpression> args) {
        super(line);
        this.target = target;
        this.name = name;
        this.args = args;
    }

    @Override public String getLabel() { return "MethodCall " + name + "(" + args.size() + " args)"; }
    @Override public List<ASTNode> getChildren() { return children(target, args); }
}
