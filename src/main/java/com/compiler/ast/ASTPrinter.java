package com.compiler.ast;

import java.util.List;

/** Prints an AST as a tree using box-drawing characters. */
public final class ASTPrinter {

    private ASTPrinter() { }

    public static String print(ASTNode root) {
        StringBuilder sb = new StringBuilder();
        if (root == null) return "<empty AST>\n";
        sb.append(format(root)).append('\n');
        printChildren(root, "", sb);
        return sb.toString();
    }

    private static void printChildren(ASTNode node, String prefix, StringBuilder sb) {
        List<ASTNode> kids = node.getChildren();
        for (int i = 0; i < kids.size(); i++) {
            ASTNode child = kids.get(i);
            boolean last = i == kids.size() - 1;
            sb.append(prefix).append(last ? "└── " : "├── ")
              .append(format(child)).append('\n');
            printChildren(child, prefix + (last ? "    " : "│   "), sb);
        }
    }

    private static String format(ASTNode node) {
        return node.getNodeName() + ": " + node.getLabel()
                + "  [line " + node.getLine() + "]";
    }
}
