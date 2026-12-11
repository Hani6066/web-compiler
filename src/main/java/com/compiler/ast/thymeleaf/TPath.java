package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/**
 * Property navigation / method call: user.address?.city, #lists.size(users).
 * root = first identifier (user), utility = true when it starts with '#'.
 */
public class TPath extends TNode {
    public final String root;
    public final boolean utility;
    public final String text;
    public final List<TNode> arguments;   // arguments of calls / indexes in the path

    public TPath(int line, String root, boolean utility, String text, List<TNode> arguments) {
        super(line);
        this.root = root;
        this.utility = utility;
        this.text = text;
        this.arguments = arguments;
    }

    @Override public String getLabel() { return (utility ? "UtilityCall " : "Path ") + text; }
    @Override public List<ASTNode> getChildren() { return children(arguments); }
}
