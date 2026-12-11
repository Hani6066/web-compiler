package com.compiler.semantic;

/** A syntax or semantic error / warning reported to the user. */
public record Diagnostic(Severity severity, String phase, String file, int line, String message) {

    public enum Severity { ERROR, WARNING, INFO }

    @Override
    public String toString() {
        return String.format("[%-7s] %-9s %s:%d  %s", severity, phase, file, line, message);
    }
}
