package com.compiler.symbol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A scope (global, class, method, block, html element ...).
 * Scopes form a tree: lookup searches the current scope then its parents.
 */
public class Scope {

    public enum Kind { GLOBAL, FILE, CLASS, METHOD, BLOCK, LAMBDA, TEMPLATE, ELEMENT, STYLESHEET }

    private final String name;
    private final Kind kind;
    private final Scope parent;
    private final int depth;
    private final Map<String, Symbol> symbols = new LinkedHashMap<>();
    private final List<Scope> children = new ArrayList<>();

    public Scope(String name, Kind kind, Scope parent) {
        this.name = name;
        this.kind = kind;
        this.parent = parent;
        this.depth = parent == null ? 0 : parent.depth + 1;
        if (parent != null) parent.children.add(this);
    }

    /** Adds a symbol; returns the previous symbol when the name is already declared here. */
    public Symbol define(Symbol s) {
        String key = s.getKind() + ":" + s.getName();
        Symbol old = symbols.get(key);
        if (old != null) return old;
        symbols.put(key, s);
        s.setScope(this);
        return null;
    }

    /** Renames a symbol of this scope; returns false if the new name is already taken. */
    boolean rename(Symbol s, String newName) {
        String oldKey = s.getKind() + ":" + s.getName();
        if (symbols.get(oldKey) != s) return false;
        if (s.getName().equals(newName)) return true;
        String newKey = s.getKind() + ":" + newName;
        if (symbols.containsKey(newKey)) return false;
        symbols.remove(oldKey);
        s.setName(newName);
        symbols.put(newKey, s);
        return true;
    }

    /** Looks the name up in this scope and then in the enclosing scopes. */
    public Symbol resolve(String name, SymbolKind... kinds) {
        for (Scope sc = this; sc != null; sc = sc.parent) {
            Symbol s = sc.resolveLocal(name, kinds);
            if (s != null) return s;
        }
        return null;
    }

    public Symbol resolveLocal(String name, SymbolKind... kinds) {
        for (Symbol s : symbols.values()) {
            if (!s.getName().equals(name)) continue;
            if (kinds.length == 0) return s;
            for (SymbolKind k : kinds) if (s.getKind() == k) return s;
        }
        return null;
    }

    public String getName() { return name; }
    public Kind getKind() { return kind; }
    public Scope getParent() { return parent; }
    public int getDepth() { return depth; }
    public Map<String, Symbol> getSymbols() { return symbols; }
    public List<Scope> getChildren() { return children; }

    /** Full path such as UserController.java > UserController > list(Model) */
    public String path() {
        if (parent == null) return name;              // global
        if (parent.parent == null) return name;       // direct child of global
        return parent.path() + " > " + name;
    }
}
