package com.compiler.semantic;

import com.compiler.ast.css.CStylesheet;
import com.compiler.ast.html.HDocument;
import com.compiler.ast.java.JCompilationUnit;
import com.compiler.symbol.Symbol;
import com.compiler.symbol.SymbolKind;
import com.compiler.symbol.SymbolTable;

import java.util.*;

/**
 * Builds the symbol table from all ASTs and runs the cross-language checks
 * that relate Spring Boot controllers, Thymeleaf templates and CSS.
 */
public class SemanticAnalyzer {

    private final SymbolTable table = new SymbolTable();
    private final ProjectContext project = new ProjectContext();
    private final ErrorReporter reporter;

    public SemanticAnalyzer(ErrorReporter reporter) {
        this.reporter = reporter;
    }

    public SymbolTable getSymbolTable() { return table; }

    /**
     * @param templates template name (e.g. "users/list") -> AST
     */
    public void analyze(List<JCompilationUnit> javaFiles, Map<String, HDocument> templates, List<CStylesheet> styles) {
        JavaSymbolCollector javaCollector = new JavaSymbolCollector(table, reporter, project);
        CSSSymbolCollector cssCollector = new CSSSymbolCollector(table, reporter, project);
        TemplateSymbolCollector thCollector = new TemplateSymbolCollector(table, reporter, project, cssCollector);

        for (JCompilationUnit cu : javaFiles) javaCollector.collect(cu);
        for (CStylesheet s : styles) cssCollector.collect(s);
        templates.forEach((name, doc) -> thCollector.declare(doc, name));
        templates.forEach((name, doc) -> thCollector.collect(doc, name));

        crossChecks();
    }

    private void crossChecks() {
        String phase = "CROSS";

        // 1) every view returned by a controller must have a template
        project.viewSources.forEach((view, ref) -> {
            if (!project.templates.containsKey(view)) {
                reporter.error(phase, ref.file(), ref.line(),
                        "View '" + view + "' not found: expected templates/" + view + ".html");
            }
        });

        // 2) redirect:/x must match an existing route
        for (ProjectContext.Ref r : project.redirects) {
            if (!routeExists(r.name())) {
                reporter.error(phase, r.file(), r.line(), "Redirect target '" + r.name() + "' does not match any @...Mapping route");
            }
        }

        // 3) links @{/x} should point to a route (static resources are skipped)
        for (ProjectContext.Ref l : project.linkRefs) {
            String url = l.name();
            if (url.startsWith("${") || url.contains("://") || url.matches(".*\\.(css|js|png|jpg|svg|ico)$")) continue;
            if (!routeExists(url)) {
                reporter.warning(phase, l.file(), l.line(), "Link '@{" + url + "}' does not match any controller route");
            }
        }

        // 4) th:replace / th:insert fragment references
        for (ProjectContext.Ref f : project.fragmentRefs) {
            String[] parts = f.name().split(" :: ");
            String tpl = parts[0];
            String sel = parts.length > 1 ? parts[1] : "null";
            if (!project.templates.containsKey(tpl)) {
                reporter.error(phase, f.file(), f.line(), "Fragment template '" + tpl + "' not found");
            } else if (!sel.equals("null") && !project.fragments.get(tpl).contains(sel)) {
                reporter.error(phase, f.file(), f.line(), "Fragment '" + sel + "' is not defined in template '" + tpl + "'");
            }
        }

        // 5) HTML classes vs CSS classes
        Set<String> cssClasses = new HashSet<>();
        for (Symbol s : table.ofKind(SymbolKind.CSS_CLASS)) cssClasses.add(s.getName());
        Set<String> usedClasses = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (ProjectContext.Ref c : project.htmlClassRefs) {
            usedClasses.add(c.name());
            if (!cssClasses.contains(c.name()) && reported.add(c.name() + c.file())) {
                reporter.warning(phase, c.file(), c.line(), "CSS class '" + c.name() + "' is used in HTML but not defined in any stylesheet");
            }
        }
        Set<String> unusedReported = new HashSet<>();
        for (Symbol s : table.ofKind(SymbolKind.CSS_CLASS)) {
            if (!usedClasses.contains(s.getName()) && unusedReported.add(s.getName())) {
                reporter.info(phase, s.getFile(), s.getLine(), "CSS class '" + s.getName() + "' is never used in any template");
            }
        }

        // 6) var(--x) must be defined
        Set<String> customProps = new HashSet<>();
        for (Symbol s : table.ofKind(SymbolKind.CSS_CUSTOM_PROPERTY)) customProps.add(s.getName());
        for (ProjectContext.Ref v : project.cssVarRefs) {
            if (!customProps.contains(v.name())) {
                reporter.warning(phase, v.file(), v.line(), "Custom property '" + v.name() + "' is used but never defined");
            }
        }

        // 7) model attributes that no template reads
        Set<String> unusedAttr = new LinkedHashSet<>();
        for (Symbol s : table.ofKind(SymbolKind.MODEL_ATTRIBUTE)) {
            if (!project.usedModelVariables.contains(s.getName()) && unusedAttr.add(s.getName())) {
                reporter.info(phase, s.getFile(), s.getLine(), "Model attribute '" + s.getName() + "' is never used in a template");
            }
        }
    }

    /** "/users/5/edit" or "/users/{id}/edit" matches route "GET /users/{id}/edit" */
    private boolean routeExists(String url) {
        String path = url.split("\\?")[0];
        if (path.isEmpty()) path = "/";
        String[] segs = path.split("/");
        for (String route : project.routes) {
            String rp = route.substring(route.indexOf(' ') + 1);
            String[] rsegs = rp.split("/");
            if (rsegs.length != segs.length) continue;
            boolean ok = true;
            for (int i = 0; i < segs.length && ok; i++) {
                boolean var = rsegs[i].startsWith("{") || segs[i].startsWith("{") || segs[i].startsWith("${");
                if (!var && !rsegs[i].equals(segs[i])) ok = false;
            }
            if (ok) return true;
        }
        return false;
    }
}
