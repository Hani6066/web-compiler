package com.compiler.symbol;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The Symbol Table: a tree of scopes plus a flat list of every symbol
 * for fast cross-language queries (e.g. "all MODEL_ATTRIBUTE symbols").
 */
public class SymbolTable {

    private final Scope global = new Scope("global", Scope.Kind.GLOBAL, null);
    private final List<Symbol> all = new ArrayList<>();
    private Scope current = global;

    public Scope global() { return global; }
    public Scope current() { return current; }

    public Scope enterScope(String name, Scope.Kind kind) {
        current = new Scope(name, kind, current);
        return current;
    }

    public void exitScope() {
        if (current.getParent() != null) current = current.getParent();
    }

    /** Defines in the current scope; returns the existing symbol on redeclaration (else null). */
    public Symbol define(Symbol s) {
        return defineIn(current, s);
    }

    public Symbol defineIn(Scope scope, Symbol s) {
        Symbol old = scope.define(s);
        if (old == null) all.add(s);
        return old;
    }

    public Symbol resolve(String name, SymbolKind... kinds) {
        return current.resolve(name, kinds);
    }

    // ------------------------------------------------------------------
    // Modify
    // ------------------------------------------------------------------

    /** Changes the type / info of a symbol that belongs to this table. */
    public boolean updateType(Symbol s, String newType) {
        if (!contains(s)) return false;
        s.setType(newType);
        return true;
    }

    /** Renames a symbol; fails if the same kind and name already exist in its scope. */
    public boolean rename(Symbol s, String newName) {
        if (newName == null || newName.isBlank() || !contains(s)) return false;
        return s.getScope().rename(s, newName);
    }

    private boolean contains(Symbol s) {
        return s != null && all.stream().anyMatch(x -> x == s);
    }

    // ------------------------------------------------------------------
    // Query
    // ------------------------------------------------------------------

    public List<Symbol> all() { return all; }

    /** Every symbol with this name, in any scope. */
    public List<Symbol> findByName(String name) {
        return find(s -> s.getName().equals(name));
    }

    /** Every symbol declared in this file. */
    public List<Symbol> findInFile(String file) {
        return find(s -> file.equals(s.getFile()));
    }

    public List<Symbol> find(Predicate<Symbol> p) {
        return all.stream().filter(p).toList();
    }

    public List<Symbol> ofKind(SymbolKind k) {
        return find(s -> s.getKind() == k);
    }

    // ------------------------------------------------------------------
    // Printing
    // ------------------------------------------------------------------

    /** Prints every symbol as a table. */
    public String toTable() {
        String fmt = "| %-4s | %-26s | %-20s | %-36s | %-60s | %-5s |%n";
        String sep = "+" + "-".repeat(6) + "+" + "-".repeat(28) + "+" + "-".repeat(22) + "+"
                + "-".repeat(38) + "+" + "-".repeat(62) + "+" + "-".repeat(7) + "+\n";
        StringBuilder sb = new StringBuilder(sep);
        sb.append(String.format(fmt, "#", "Name", "Kind", "Type / Info", "Scope", "Line"));
        sb.append(sep);
        int i = 1;
        for (Symbol s : all) {
            sb.append(String.format(fmt, i++, cut(s.getName(), 26), s.getKind(), cut(s.getType(), 36),
                    cut(s.getScope().path(), 60), s.getLine()));
        }
        sb.append(sep);
        return sb.toString();
    }

    /** Prints the scope tree. */
    public String toScopeTree() {
        StringBuilder sb = new StringBuilder();
        printScope(global, "", true, sb, true);
        return sb.toString();
    }

    private void printScope(Scope s, String prefix, boolean last, StringBuilder sb, boolean root) {
        sb.append(prefix).append(root ? "" : (last ? "└── " : "├── "))
          .append("[").append(s.getKind()).append("] ").append(s.getName())
          .append("  (").append(s.getSymbols().size()).append(" symbols)\n");
        String childPrefix = root ? "" : prefix + (last ? "    " : "│   ");
        List<Scope> kids = s.getChildren();
        for (int i = 0; i < kids.size(); i++) {
            printScope(kids.get(i), childPrefix, i == kids.size() - 1, sb, false);
        }
    }

    private static String cut(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 3) + "...";
    }
}
