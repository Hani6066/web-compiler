package com.compiler.ast.css;

import java.util.List;

/** property: value !important; */
public class CDeclaration extends CNode {
    public final String property;
    public final String value;
    public final boolean important;
    public final List<String> varReferences;   // custom properties used through var(--x)

    public CDeclaration(int line, String property, String value, boolean important, List<String> varReferences) {
        super(line);
        this.property = property;
        this.value = value;
        this.important = important;
        this.varReferences = varReferences;
    }

    @Override public String getLabel() {
        return "Declaration " + property + ": " + value + (important ? " !important" : "");
    }
}
