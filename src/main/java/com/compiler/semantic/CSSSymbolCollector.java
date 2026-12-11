package com.compiler.semantic;

import com.compiler.ast.css.*;
import com.compiler.symbol.*;

/** Fills the symbol table with CSS classes, ids, custom properties and keyframes. */
public class CSSSymbolCollector {

    private final SymbolTable table;
    private final ErrorReporter reporter;
    private final ProjectContext project;

    public CSSSymbolCollector(SymbolTable table, ErrorReporter reporter, ProjectContext project) {
        this.table = table;
        this.reporter = reporter;
        this.project = project;
    }

    public void collect(CStylesheet sheet) {
        table.defineIn(table.global(), new Symbol(sheet.fileName, SymbolKind.STYLESHEET, null, sheet.fileName, 1));
        table.enterScope(sheet.fileName, Scope.Kind.STYLESHEET);
        for (CNode n : sheet.statements) statement(n, sheet.fileName);
        table.exitScope();
    }

    private void statement(CNode n, String file) {
        if (n instanceof CRuleSet r) {
            for (CSelector sel : r.selectors) {
                for (CSimpleSelector s : sel.parts) {
                    if (s.kind == CSimpleSelector.Kind.CLASS) {
                        table.define(new Symbol(s.value, SymbolKind.CSS_CLASS, "selector \"" + sel.text + "\"", file, s.getLine()));
                    } else if (s.kind == CSimpleSelector.Kind.ID) {
                        table.define(new Symbol(s.value, SymbolKind.CSS_ID, "selector \"" + sel.text + "\"", file, s.getLine()));
                    }
                }
            }
            declarations(r.declarations, file);
        } else if (n instanceof CAtRule a) {
            if (a.name.equalsIgnoreCase("@keyframes")) {
                table.define(new Symbol(a.prelude, SymbolKind.CSS_KEYFRAMES, null, file, a.getLine()));
            }
            for (CNode child : a.body) {
                if (child instanceof CDeclaration d) declarations(java.util.List.of(d), file);
                else statement(child, file);
            }
        }
    }

    private void declarations(java.util.List<CDeclaration> decls, String file) {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (CDeclaration d : decls) {
            if (d.property.startsWith("--")) {
                table.defineIn(table.global(), new Symbol(d.property, SymbolKind.CSS_CUSTOM_PROPERTY, d.value, file, d.getLine()));
            } else if (!seen.add(d.property)) {
                reporter.warning("SEMANTIC", file, d.getLine(), "Property '" + d.property + "' is declared twice in the same rule");
            }
            for (String v : d.varReferences) project.cssVarRefs.add(new ProjectContext.Ref(v, file, d.getLine()));
        }
    }
}
