package com.compiler.semantic;

import com.compiler.ast.ASTNode;
import com.compiler.ast.html.*;
import com.compiler.ast.thymeleaf.*;
import com.compiler.symbol.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Walks the HTML + Thymeleaf AST, fills the symbol table and checks:
 *  - th:each / th:with / th:object create new (nested) scopes
 *  - ${var} must be a Thymeleaf local variable or a Model attribute
 *    added by the controller that returns this view
 *  - *{field} must be inside an element that has th:object
 *  - duplicate HTML ids
 *  - collects fragments, links, classes for the cross-language checks
 */
public class TemplateSymbolCollector {

    private static final Set<String> BUILT_INS = Set.of("param", "session", "application", "request",
            "response", "this", "root", "vars", "locale", "execInfo", "true", "false", "null");
    private static final Pattern QUOTED = Pattern.compile("'([^']*)'");

    private final SymbolTable table;
    private final ErrorReporter reporter;
    private final ProjectContext project;
    private final CSSSymbolCollector css;

    private String file;
    private String template;
    private Scope templateScope;

    public TemplateSymbolCollector(SymbolTable table, ErrorReporter reporter, ProjectContext project,
                                   CSSSymbolCollector css) {
        this.table = table;
        this.reporter = reporter;
        this.project = project;
        this.css = css;
    }

    /** First pass: register the template and its fragments (so other templates can reference them). */
    public void declare(HDocument doc, String templateName) {
        project.templates.put(templateName, doc.fileName);
        table.defineIn(table.global(), new Symbol(templateName, SymbolKind.TEMPLATE, doc.fileName, doc.fileName, 1));
        Set<String> frags = project.fragments.computeIfAbsent(templateName, k -> new LinkedHashSet<>());
        collectFragmentNames(doc.nodes, frags);
    }

    private void collectFragmentNames(List<HNode> nodes, Set<String> out) {
        for (HNode n : nodes) {
            if (n instanceof HElement e) {
                HAttribute f = thAttr(e, "fragment");
                if (f != null && f.expression instanceof TFragmentDef d) out.add(d.name);
                collectFragmentNames(e.children, out);
            }
        }
    }

    /** Second pass: scopes, symbols and checks. */
    public void collect(HDocument doc, String templateName) {
        file = doc.fileName;
        template = templateName;
        templateScope = table.enterScope(doc.fileName, Scope.Kind.TEMPLATE);
        for (HNode n : doc.nodes) node(n);
        table.exitScope();
    }

    private static HAttribute thAttr(HElement e, String name) {
        HAttribute a = e.attribute("th:" + name);
        return a != null ? a : e.attribute("data-th-" + name);
    }

    private void node(HNode n) {
        if (n instanceof HElement e) element(e);
        else if (n instanceof HText t) for (TNode x : t.inlineExpressions) expr(x, false);
        else if (n instanceof HStyle s) css.collect(s.stylesheet);
    }

    private void element(HElement e) {
        HAttribute each = thAttr(e, "each");
        HAttribute with = thAttr(e, "with");
        HAttribute object = thAttr(e, "object");
        HAttribute fragment = thAttr(e, "fragment");
        boolean newScope = each != null || with != null || object != null || fragment != null;

        // th:each iterable is evaluated in the OUTER scope
        if (each != null && each.expression instanceof TEach te) expr(te.iterable, false);

        if (newScope) table.enterScope("<" + e.tag + "> line " + e.getLine(), Scope.Kind.ELEMENT);

        if (each != null && each.expression instanceof TEach te) {
            table.define(new Symbol(te.itemVar, SymbolKind.TH_ITERATION_VAR, "item of " + exprText(each), file, each.getLine()));
            if (te.statusVar != null) {
                table.define(new Symbol(te.statusVar, SymbolKind.TH_STATUS_VAR, "IterationStatus", file, each.getLine()));
            }
        }
        if (fragment != null && fragment.expression instanceof TFragmentDef d) {
            table.defineIn(templateScope, new Symbol(d.name, SymbolKind.TH_FRAGMENT,
                    "params=" + d.params, file, fragment.getLine()));
            for (String p : d.params) table.define(new Symbol(p, SymbolKind.TH_LOCAL_VAR, "fragment parameter", file, fragment.getLine()));
        }
        if (with != null && with.expression instanceof TAssignments as) {
            for (TAssignment a : as.assignments) {
                expr(a.value, false);
                table.define(new Symbol(a.name, SymbolKind.TH_LOCAL_VAR, "th:with", file, a.getLine()));
            }
        }
        if (object != null && object.expression != null) {
            expr(object.expression, false);
            table.define(new Symbol("th:object", SymbolKind.TH_FORM_OBJECT, object.value, file, object.getLine()));
        }

        for (HAttribute a : e.attributes) {
            if (a == each || a == with || a == object || a == fragment) continue;
            attribute(e, a);
        }
        for (HNode child : e.children) node(child);

        if (newScope) table.exitScope();
    }

    private static String exprText(HAttribute a) {
        return a.value.substring(a.value.indexOf(':') + 1).trim();
    }

    private void attribute(HElement e, HAttribute a) {
        if (a.name.equals("id") && a.value != null) {
            Symbol prev = table.defineIn(templateScope, new Symbol(a.value, SymbolKind.HTML_ID, "<" + e.tag + ">", file, a.getLine()));
            if (prev != null) reporter.error("SEMANTIC", file, a.getLine(),
                    "Duplicate id '" + a.value + "' (first defined at line " + prev.getLine() + ")");
        } else if (a.name.equals("class") && a.value != null) {
            for (String c : a.value.trim().split("\\s+")) {
                if (!c.isEmpty()) project.htmlClassRefs.add(new ProjectContext.Ref(c, file, a.getLine()));
            }
        } else if (a.isThymeleaf() && a.expression != null) {
            String th = a.thName();
            if (th.equals("classappend") || th.equals("class")) {
                Matcher m = QUOTED.matcher(a.value);
                while (m.find()) for (String c : m.group(1).trim().split("\\s+"))
                    if (!c.isEmpty()) project.htmlClassRefs.add(new ProjectContext.Ref(c, file, a.getLine()));
            }
            if (th.equals("replace") || th.equals("insert") || th.equals("include")) {
                if (a.expression instanceof TFragmentExpr f) {
                    project.fragmentRefs.add(new ProjectContext.Ref(f.template + " :: " + f.selector, file, a.getLine()));
                }
            }
            expr(a.expression, false);
        }
    }

    // ------------------------------------------------------------------ expressions

    /** @param inVariable true when inside ${...} (paths are variable names there) */
    private void expr(ASTNode n, boolean inVariable) {
        if (n == null) return;
        if (n instanceof TVariableExpr v) {
            expr(v.inner, true);
            return;
        }
        if (n instanceof TSelectionExpr s) {
            if (table.resolve("th:object", SymbolKind.TH_FORM_OBJECT) == null) {
                reporter.error("SEMANTIC", file, s.getLine(),
                        "Selection expression *{...} used outside of an element with th:object");
            }
            // paths inside *{} are properties of the form object -> not resolved
            for (ASTNode c : s.inner.getChildren()) expr(c, true);
            return;
        }
        if (n instanceof TPath p) {
            if (inVariable && !p.utility) resolveVariable(p);
            for (TNode arg : p.arguments) expr(arg, inVariable);
            return;
        }
        if (n instanceof TLinkExpr l) {
            table.define(new Symbol(l.url, SymbolKind.LINK_URL, l.params.isEmpty() ? null : "params=" + l.params.keySet(), file, l.getLine()));
            project.linkRefs.add(new ProjectContext.Ref(l.url, file, l.getLine()));
        } else if (n instanceof TMessageExpr m) {
            table.define(new Symbol(m.key, SymbolKind.MESSAGE_KEY, null, file, m.getLine()));
        } else if (n instanceof TFragmentExpr f && !project.fragmentRefs.stream()
                .anyMatch(r -> r.line() == f.getLine() && r.file().equals(file))) {
            project.fragmentRefs.add(new ProjectContext.Ref(f.template + " :: " + f.selector, file, f.getLine()));
        }
        for (ASTNode c : n.getChildren()) expr(c, inVariable);
    }

    private void resolveVariable(TPath p) {
        String root = p.root;
        if (BUILT_INS.contains(root)) return;
        Symbol local = table.resolve(root, SymbolKind.TH_ITERATION_VAR, SymbolKind.TH_STATUS_VAR, SymbolKind.TH_LOCAL_VAR);
        if (local != null) return;

        project.usedModelVariables.add(root);
        Set<String> model = project.viewModel.get(template);
        if (model != null) {
            if (!model.contains(root)) {
                reporter.warning("SEMANTIC", file, p.getLine(), "Variable '" + root + "' is not declared: it is not a "
                        + "th:each/th:with variable and the controller returning view '" + template
                        + "' does not add it to the Model " + model);
            }
        } else {
            // template not returned directly by a controller (e.g. a fragment file)
            boolean anywhere = project.viewModel.values().stream().anyMatch(s -> s.contains(root));
            if (!anywhere) {
                reporter.warning("SEMANTIC", file, p.getLine(), "Variable '" + root + "' is never added to any Model");
            }
        }
    }
}
