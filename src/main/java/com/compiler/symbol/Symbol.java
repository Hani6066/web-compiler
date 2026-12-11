package com.compiler.symbol;

/**
 * One entry of the symbol table.
 *  name  : identifier
 *  kind  : what it is (class, field, th:each variable, css class ...)
 *  type  : data type or extra info (e.g. return type, route method)
 *  scope : the scope in which it is declared
 */
public class Symbol {
    private final String name;
    private final SymbolKind kind;
    private final String type;
    private final String file;
    private final int line;
    private Scope scope;

    public Symbol(String name, SymbolKind kind, String type, String file, int line) {
        this.name = name;
        this.kind = kind;
        this.type = type == null ? "-" : type;
        this.file = file;
        this.line = line;
    }

    public String getName() { return name; }
    public SymbolKind getKind() { return kind; }
    public String getType() { return type; }
    public String getFile() { return file; }
    public int getLine() { return line; }
    public Scope getScope() { return scope; }
    void setScope(Scope scope) { this.scope = scope; }

    @Override
    public String toString() {
        return kind + " " + name + " : " + type;
    }
}
