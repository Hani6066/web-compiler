package com.compiler.ast.java;

public class JImport extends JNode {
    public final String name;
    public final boolean isStatic;
    public final boolean wildcard;

    public JImport(int line, String name, boolean isStatic, boolean wildcard) {
        super(line);
        this.name = name;
        this.isStatic = isStatic;
        this.wildcard = wildcard;
    }

    /** Simple name, e.g. org.springframework.ui.Model -> Model */
    public String simpleName() {
        return name.substring(name.lastIndexOf('.') + 1);
    }

    @Override public String getLabel() {
        return "Import " + (isStatic ? "static " : "") + name + (wildcard ? ".*" : "");
    }
}
