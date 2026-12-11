package com.compiler.ast.css;

/** One simple selector: element, .class, #id, [attr], :pseudo ... */
public class CSimpleSelector extends CNode {
    public enum Kind { ELEMENT, UNIVERSAL, CLASS, ID, ATTRIBUTE, PSEUDO_CLASS, PSEUDO_ELEMENT, KEYFRAME }

    public final Kind kind;
    public final String value;
    /** combinator before this selector: "descendant", ">", "+", "~" or null (same compound) */
    public final String combinator;

    public CSimpleSelector(int line, Kind kind, String value, String combinator) {
        super(line);
        this.kind = kind;
        this.value = value;
        this.combinator = combinator;
    }

    @Override public String getLabel() {
        return (combinator != null ? "[" + combinator + "] " : "") + kind + " " + value;
    }
}
