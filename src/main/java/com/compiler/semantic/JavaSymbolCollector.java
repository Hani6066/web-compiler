package com.compiler.semantic;

import com.compiler.ast.java.*;
import com.compiler.symbol.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Walks the Java AST, fills the symbol table and performs Java semantic
 * checks:
 *  - duplicate classes / fields / methods / local variables
 *  - undeclared identifiers inside method bodies
 *  - Spring: routes (@GetMapping ...), duplicate routes, {pathVar} without @PathVariable
 *  - Spring MVC: model.addAttribute("x", ..) and returned view names
 */
public class JavaSymbolCollector {

    private static final Set<String> STEREOTYPES = Set.of("Controller", "RestController", "Service",
            "Repository", "Component", "Entity", "Configuration", "SpringBootApplication");
    private static final Map<String, String> MAPPINGS = Map.of("GetMapping", "GET", "PostMapping", "POST",
            "PutMapping", "PUT", "DeleteMapping", "DELETE", "PatchMapping", "PATCH", "RequestMapping", "ANY");
    private static final Pattern PATH_VAR = Pattern.compile("\\{(\\w+)}");

    private final SymbolTable table;
    private final ErrorReporter reporter;
    private final ProjectContext project;
    private String file;
    private String currentClass;
    private boolean restController;
    private JMethodDecl currentMethod;
    private final Set<String> methodModelAttrs = new LinkedHashSet<>();
    private final List<String> methodViews = new ArrayList<>();

    public JavaSymbolCollector(SymbolTable table, ErrorReporter reporter, ProjectContext project) {
        this.table = table;
        this.reporter = reporter;
        this.project = project;
    }

    private void error(int line, String msg) { reporter.error("SEMANTIC", file, line, msg); }
    private void warn(int line, String msg) { reporter.warning("SEMANTIC", file, line, msg); }

    public void collect(JCompilationUnit cu) {
        file = cu.fileName;
        table.enterScope(cu.fileName, Scope.Kind.FILE);
        table.define(new Symbol(cu.packageName, SymbolKind.PACKAGE, null, file, cu.getLine()));
        for (JImport im : cu.imports) {
            Symbol old = table.define(new Symbol(im.wildcard ? im.name + ".*" : im.simpleName(),
                    SymbolKind.IMPORT, im.name, file, im.getLine()));
            if (old != null) warn(im.getLine(), "Duplicate import '" + im.name + "'");
        }
        for (JClassDecl c : cu.types) collectClass(c);
        table.exitScope();
    }

    // ------------------------------------------------------------ classes
    private void collectClass(JClassDecl c) {
        currentClass = c.name;
        restController = c.annotation("RestController") != null;
        SymbolKind kind = c.kind == JClassDecl.Kind.CLASS ? SymbolKind.CLASS : SymbolKind.INTERFACE;
        String info = c.superClass != null ? "extends " + c.superClass : (c.interfaces.isEmpty() ? null : "implements " + c.interfaces);
        Symbol old = table.defineIn(table.global(), new Symbol(c.name, kind, info, file, c.getLine()));
        if (old != null) error(c.getLine(), "Class '" + c.name + "' is already declared in " + old.getFile());

        for (JAnnotation a : c.annotations) {
            if (STEREOTYPES.contains(simple(a.name))) {
                table.define(new Symbol(c.name, SymbolKind.SPRING_COMPONENT, "@" + simple(a.name), file, a.getLine()));
            }
        }
        String prefix = "";
        JAnnotation rm = c.annotation("RequestMapping");
        if (rm != null) prefix = mappingPath(rm);

        table.enterScope(c.name, Scope.Kind.CLASS);
        // 1st pass: declare all fields and methods (so they can be used before declaration)
        for (JNode m : c.members) {
            if (m instanceof JFieldDecl f) {
                Symbol prev = table.define(new Symbol(f.name, SymbolKind.FIELD, f.type, file, f.getLine()));
                if (prev != null) error(f.getLine(), "Field '" + f.name + "' already declared at line " + prev.getLine());
            } else if (m instanceof JMethodDecl md) {
                SymbolKind k = md.constructor ? SymbolKind.CONSTRUCTOR : SymbolKind.METHOD;
                Symbol prev = table.define(new Symbol(md.signature(), k, md.constructor ? c.name : md.returnType, file, md.getLine()));
                if (prev != null) error(md.getLine(), "Method '" + md.signature() + "' already declared at line " + prev.getLine());
                if (md.constructor && !md.name.equals(c.name)) error(md.getLine(), "Method '" + md.name + "' has no return type");
            }
        }
        // 2nd pass: method bodies
        for (JNode m : c.members) {
            if (m instanceof JMethodDecl md) collectMethod(md, prefix);
        }
        table.exitScope();
    }

    private static String simple(String qualified) {
        return qualified.substring(qualified.lastIndexOf('.') + 1);
    }

    /** @GetMapping("/x") / @GetMapping(value="/x") / @GetMapping(path="/x") */
    private static String mappingPath(JAnnotation a) {
        String v = a.stringArg("value");
        if (v == null) v = a.stringArg("path");
        if (v == null && a.arguments.get("value") instanceof JArrayInit arr && !arr.elements.isEmpty()
                && arr.elements.get(0) instanceof JLiteral l) v = l.unquoted();
        return v == null ? "" : v;
    }

    // ------------------------------------------------------------ methods
    private void collectMethod(JMethodDecl md, String classPrefix) {
        currentMethod = md;
        methodModelAttrs.clear();
        methodViews.clear();

        // Spring route
        for (JAnnotation a : md.annotations) {
            String verb = MAPPINGS.get(simple(a.name));
            if (verb == null) continue;
            String path = (classPrefix + mappingPath(a)).replaceAll("//+", "/");
            if (path.isEmpty()) path = "/";
            String route = verb + " " + path;
            Symbol prev = table.defineIn(table.global(), new Symbol(route, SymbolKind.ROUTE,
                    currentClass + "." + md.signature(), file, a.getLine()));
            if (prev != null) error(a.getLine(), "Ambiguous mapping: route '" + route + "' already mapped to " + prev.getType());
            project.routes.add(route);
            checkPathVariables(md, path, a.getLine());
        }

        table.enterScope(md.signature(), Scope.Kind.METHOD);
        for (JParam p : md.params) {
            Symbol prev = table.define(new Symbol(p.name, SymbolKind.PARAMETER, p.type, file, p.getLine()));
            if (prev != null) error(p.getLine(), "Duplicate parameter '" + p.name + "'");
        }
        if (md.body != null) {
            for (JStatement s : md.body.statements) statement(s);
        }
        table.exitScope();

        // Spring MVC: link the returned views with the model attributes
        for (String view : methodViews) {
            project.viewModel.computeIfAbsent(view, k -> new LinkedHashSet<>()).addAll(methodModelAttrs);
        }
        currentMethod = null;
    }

    private void checkPathVariables(JMethodDecl md, String path, int line) {
        Matcher m = PATH_VAR.matcher(path);
        while (m.find()) {
            String var = m.group(1);
            boolean found = false;
            for (JParam p : md.params) {
                for (JAnnotation a : p.annotations) {
                    if (!simple(a.name).equals("PathVariable")) continue;
                    String explicit = a.stringArg("value") != null ? a.stringArg("value") : a.stringArg("name");
                    if (var.equals(explicit) || (explicit == null && var.equals(p.name))) found = true;
                }
            }
            if (!found) error(line, "Path variable '{" + var + "}' has no matching @PathVariable parameter in " + md.signature());
        }
    }

    // ------------------------------------------------------------ statements
    private void statement(JStatement s) {
        if (s == null) return;
        if (s instanceof JBlock b) {
            table.enterScope("block@" + b.getLine(), Scope.Kind.BLOCK);
            for (JStatement st : b.statements) statement(st);
            table.exitScope();
        } else if (s instanceof JLocalVarDecl v) {
            expression(v.initializer);
            declareLocal(v.name, v.type, v.getLine());
        } else if (s instanceof JIf i) {
            expression(i.condition);
            statement(i.thenStmt);
            statement(i.elseStmt);
        } else if (s instanceof JWhile w) {
            expression(w.condition);
            statement(w.body);
        } else if (s instanceof JForEach fe) {
            expression(fe.iterable);
            table.enterScope("for-each@" + fe.getLine(), Scope.Kind.BLOCK);
            declareLocal(fe.varName, fe.varType, fe.getLine());
            statement(fe.body);
            table.exitScope();
        } else if (s instanceof JFor f) {
            table.enterScope("for@" + f.getLine(), Scope.Kind.BLOCK);
            for (JNode n : f.init) {
                if (n instanceof JLocalVarDecl v) { expression(v.initializer); declareLocal(v.name, v.type, v.getLine()); }
                else if (n instanceof JExpression e) expression(e);
            }
            expression(f.condition);
            for (JExpression e : f.update) expression(e);
            statement(f.body);
            table.exitScope();
        } else if (s instanceof JReturn r) {
            expression(r.value);
            if (r.value instanceof JLiteral lit && lit.kind == JLiteral.Kind.STRING && currentMethod != null) {
                recordView(lit.unquoted(), r.getLine());
            }
        } else if (s instanceof JThrow t) {
            expression(t.value);
        } else if (s instanceof JTry t) {
            statement(t.body);
            for (JCatch c : t.catches) {
                table.enterScope("catch@" + c.getLine(), Scope.Kind.BLOCK);
                declareLocal(c.name, String.join("|", c.types), c.getLine());
                for (JStatement st : c.body.statements) statement(st);
                table.exitScope();
            }
            statement(t.finallyBlock);
        } else if (s instanceof JExprStmt e) {
            expression(e.expression);
        }
    }

    /** Java does not allow a local variable to shadow another local / parameter. */
    private void declareLocal(String name, String type, int line) {
        Symbol existing = table.resolve(name, SymbolKind.LOCAL_VARIABLE, SymbolKind.PARAMETER);
        if (existing != null) {
            error(line, "Variable '" + name + "' is already defined in method " + currentMethod.signature()
                    + " (line " + existing.getLine() + ")");
            return;
        }
        table.define(new Symbol(name, SymbolKind.LOCAL_VARIABLE, type, file, line));
    }

    private void recordView(String view, int line) {
        if (view.startsWith("redirect:") || view.startsWith("forward:")) {
            project.redirects.add(new ProjectContext.Ref(view.substring(view.indexOf(':') + 1), file, line));
            return;
        }
        // @ResponseBody / @RestController return data, not views
        if (currentMethod.annotation("ResponseBody") != null) return;
        if (restController) return;
        methodViews.add(view);
        project.viewSources.putIfAbsent(view, new ProjectContext.Ref(view, file, line));
        table.define(new Symbol(view, SymbolKind.VIEW_NAME, "returned by " + currentMethod.signature(), file, line));
    }

    // ------------------------------------------------------------ expressions
    private void expression(JNode e) {
        if (e == null) return;
        if (e instanceof JName n) {
            checkName(n);
        } else if (e instanceof JMethodCall c) {
            expression(c.target);
            for (JExpression a : c.args) expression(a);
            // model.addAttribute("users", users)
            if (c.name.equals("addAttribute") && c.target != null && !c.args.isEmpty()
                    && c.args.get(0) instanceof JLiteral lit && lit.kind == JLiteral.Kind.STRING) {
                methodModelAttrs.add(lit.unquoted());
                table.define(new Symbol(lit.unquoted(), SymbolKind.MODEL_ATTRIBUTE,
                        "Model attr in " + currentClass + "." + currentMethod.name + "()", file, c.getLine()));
            }
        } else if (e instanceof JLambda l) {
            table.enterScope("lambda@" + l.getLine(), Scope.Kind.LAMBDA);
            for (String p : l.params) declareLocal(p, "(inferred)", l.getLine());
            if (l.body instanceof JBlock b) { for (JStatement s : b.statements) statement(s); }
            else expression(l.body);
            table.exitScope();
        } else if (e instanceof JFieldAccess fa) {
            expression(fa.target);
        } else if (e instanceof JMethodRef mr) {
            expression(mr.target);
        } else if (e instanceof JClassLiteral) {
            // Type.class : nothing to resolve
        } else {
            for (var child : e.getChildren()) {
                if (child instanceof JNode jn) expression(jn);
            }
        }
    }

    /** A lowercase simple name must be a local variable, parameter or field. */
    private void checkName(JName n) {
        String name = n.name;
        if (name.equals("this") || name.equals("super") || name.startsWith("@")) return;
        if (Character.isUpperCase(name.charAt(0))) return;          // class name (User, HttpStatus ...)
        if (currentMethod == null) return;
        if (table.resolve(name, SymbolKind.LOCAL_VARIABLE, SymbolKind.PARAMETER, SymbolKind.FIELD) == null) {
            error(n.getLine(), "Cannot resolve symbol '" + name + "' in " + currentClass + "." + currentMethod.signature());
        }
    }
}
