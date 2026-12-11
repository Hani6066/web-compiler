package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.List;

/** th:each="item, stat : ${list}" */
public class TEach extends TNode {
    public final String itemVar;
    public final String statusVar;    // may be null
    public final TNode iterable;

    public TEach(int line, String itemVar, String statusVar, TNode iterable) {
        super(line);
        this.itemVar = itemVar;
        this.statusVar = statusVar;
        this.iterable = iterable;
    }

    @Override public String getLabel() {
        return "Each item=" + itemVar + (statusVar != null ? " status=" + statusVar : "");
    }
    @Override public List<ASTNode> getChildren() { return children(iterable); }
}
