package com.compiler.ast.html;

import com.compiler.ast.ASTNode;
import com.compiler.ast.thymeleaf.TNode;
import java.util.List;

/** name="value". For th:* attributes the value is parsed into a Thymeleaf AST. */
public class HAttribute extends HNode {
    public final String name;
    public final String value;          // without quotes, may be null
    public TNode expression;            // parsed Thymeleaf expression (th:* only)

    public HAttribute(int line, String name, String value) {
        super(line);
        this.name = name;
        this.value = value;
    }

    public boolean isThymeleaf() {
        return name.startsWith("th:") || name.startsWith("data-th-");
    }

    /** th:text -> text */
    public String thName() {
        return name.startsWith("th:") ? name.substring(3) : name.substring(8);
    }

    @Override public String getLabel() {
        return (isThymeleaf() ? "ThymeleafAttr " : "Attribute ") + name + (value != null ? "=\"" + value + "\"" : "");
    }
    @Override public List<ASTNode> getChildren() { return children(expression); }
}
