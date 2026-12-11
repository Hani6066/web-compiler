package com.compiler.ast.html;

/** <script> ... </script> (kept as raw text). */
public class HScript extends HNode {
    public final String code;

    public HScript(int line, String code) {
        super(line);
        this.code = code;
    }

    @Override public String getLabel() { return "Element <script> (" + code.trim().length() + " chars)"; }
}
