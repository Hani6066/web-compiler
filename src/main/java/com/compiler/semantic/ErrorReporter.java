package com.compiler.semantic;

import java.util.ArrayList;
import java.util.List;

/** Collects all diagnostics produced by the lexers, parsers and semantic checks. */
public class ErrorReporter {

    private final List<Diagnostic> diagnostics = new ArrayList<>();

    public void error(String phase, String file, int line, String msg) {
        diagnostics.add(new Diagnostic(Diagnostic.Severity.ERROR, phase, file, line, msg));
    }

    public void warning(String phase, String file, int line, String msg) {
        diagnostics.add(new Diagnostic(Diagnostic.Severity.WARNING, phase, file, line, msg));
    }

    public void info(String phase, String file, int line, String msg) {
        diagnostics.add(new Diagnostic(Diagnostic.Severity.INFO, phase, file, line, msg));
    }

    public List<Diagnostic> all() {
        return diagnostics;
    }

    public long count(Diagnostic.Severity s) {
        return diagnostics.stream().filter(d -> d.severity() == s).count();
    }
}
