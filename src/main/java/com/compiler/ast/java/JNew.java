package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

/** new Type(args) or new Type[size] */
public class JNew extends JExpression {
    public final String type;
    public final List<JExpression> args;
    public final boolean array;

    public JNew(int line, String type, List<JExpression> args, boolean array) {
        super(line);
        this.type = type;
        this.args = args;
        this.array = array;
    }

    @Override public String getLabel() { return (array ? "NewArray " : "NewObject ") + type; }
    @Override public List<ASTNode> getChildren() { return children(args); }
}
