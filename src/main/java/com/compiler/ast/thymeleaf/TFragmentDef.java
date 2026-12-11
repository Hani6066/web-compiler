package com.compiler.ast.thymeleaf;

import java.util.List;

/** th:fragment="name(param1, param2)" */
public class TFragmentDef extends TNode {
    public final String name;
    public final List<String> params;

    public TFragmentDef(int line, String name, List<String> params) {
        super(line);
        this.name = name;
        this.params = params;
    }

    @Override public String getLabel() { return "FragmentDef " + name + params; }
}
