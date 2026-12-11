package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** th:with="a=1, b=${x}" */
public class TAssignments extends TNode {
    public final List<TAssignment> assignments;

    public TAssignments(int line, List<TAssignment> assignments) {
        super(line);
        this.assignments = assignments;
    }

    @Override public String getLabel() { return "Assignments"; }
    @Override public List<ASTNode> getChildren() { return children(assignments); }
}
