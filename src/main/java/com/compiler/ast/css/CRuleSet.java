package com.compiler.ast.css;

import com.compiler.ast.ASTNode;
import java.util.List;

/** selector, selector { declarations } */
public class CRuleSet extends CNode {
    public final List<CSelector> selectors;
    public final List<CDeclaration> declarations;

    public CRuleSet(int line, List<CSelector> selectors, List<CDeclaration> declarations) {
        super(line);
        this.selectors = selectors;
        this.declarations = declarations;
    }

    @Override public String getLabel() { return "RuleSet"; }
    @Override public List<ASTNode> getChildren() { return children(selectors, declarations); }
}
