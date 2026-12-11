package com.compiler;

import com.compiler.ast.ASTPrinter;
import com.compiler.ast.css.CStylesheet;
import com.compiler.ast.html.HDocument;
import com.compiler.ast.java.JCompilationUnit;
import com.compiler.builder.Parsers;
import com.compiler.css.CSSLexer;

import com.compiler.html.HTMLLexer;
import com.compiler.java.JavaLexer;
import com.compiler.semantic.Diagnostic;
import com.compiler.semantic.ErrorReporter;
import com.compiler.semantic.SemanticAnalyzer;
import com.compiler.symbol.SymbolTable;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Entry point.
 *
 *  Pipeline for every file:   source -> LEXER -> tokens -> PARSER -> parse tree -> AST
 *  Then for the whole project: AST -> SYMBOL TABLE -> semantic / cross-language checks
 *
 * Input folder (default: src/main/resources/samples):
 *   *.java                       Spring Boot classes
 *   templates/**.html            Thymeleaf templates
 *   static/**.css                style sheets
 *
 * Output: printed to the console and saved to output/analysis-report.txt
 */
public class Main {

    private static final int TOKENS_TO_SHOW = 25;

    public static void main(String[] args) throws IOException {
        Path root = Paths.get(args.length > 0 ? args[0] : "src/main/resources/samples");
        if (!Files.isDirectory(root)) {
            System.err.println("Input folder not found: " + root.toAbsolutePath());
            System.err.println("Run from the project folder, or pass the folder path as the first argument.");
            return;
        }

        StringBuilder out = new StringBuilder();
        ErrorReporter reporter = new ErrorReporter();
        Parsers parsers = new Parsers(reporter);

        List<JCompilationUnit> javaAsts = new ArrayList<>();
        Map<String, HDocument> templateAsts = new LinkedHashMap<>();
        List<CStylesheet> cssAsts = new ArrayList<>();

        // ------------------------------------------------ Java
        for (Path p : files(root, ".java")) {
            String src = Files.readString(p);
            String name = p.getFileName().toString();
            section(out, "JAVA FILE: " + root.relativize(p));
            tokens(out, new JavaLexer(CharStreams.fromString(src)));
            JCompilationUnit ast = parsers.parseJava(src, name);
            out.append("\n--- AST ---\n").append(ASTPrinter.print(ast));
            javaAsts.add(ast);
        }

        // ------------------------------------------------ CSS
        for (Path p : files(root, ".css")) {
            String src = Files.readString(p);
            String name = root.relativize(p).toString().replace('\\', '/');
            section(out, "CSS FILE: " + name);
            tokens(out, new CSSLexer(CharStreams.fromString(src)));
            CStylesheet ast = parsers.parseCss(src, name);
            out.append("\n--- AST ---\n").append(ASTPrinter.print(ast));
            cssAsts.add(ast);
        }

        // ------------------------------------------------ HTML + Thymeleaf
        Path templatesDir = root.resolve("templates");
        for (Path p : files(root, ".html")) {
            String src = Files.readString(p);
            Path base = p.startsWith(templatesDir) ? templatesDir : root;
            String templateName = base.relativize(p).toString().replace('\\', '/').replaceAll("\\.html$", "");
            String name = "templates/" + templateName + ".html";
            section(out, "THYMELEAF TEMPLATE: " + name);
            tokens(out, new HTMLLexer(CharStreams.fromString(src)));
            HDocument ast = parsers.parseHtml(src, name);
            out.append("\n--- AST ---\n").append(ASTPrinter.print(ast));
            templateAsts.put(templateName, ast);
        }

        // ------------------------------------------------ Symbol table + semantic analysis
        SemanticAnalyzer analyzer = new SemanticAnalyzer(reporter);
        analyzer.analyze(javaAsts, templateAsts, cssAsts);
        SymbolTable table = analyzer.getSymbolTable();

        section(out, "SYMBOL TABLE (" + table.all().size() + " symbols)");
        out.append(table.toTable());
        section(out, "SCOPE TREE");
        out.append(table.toScopeTree());

        section(out, "DIAGNOSTICS (lexer / parser / semantic)");
        List<Diagnostic> diags = new ArrayList<>(reporter.all());
        diags.sort(Comparator.comparing(Diagnostic::severity));
        if (diags.isEmpty()) out.append("No problems found.\n");
        for (Diagnostic d : diags) out.append(d).append('\n');
        out.append(String.format("%nTotal: %d error(s), %d warning(s), %d info%n",
                reporter.count(Diagnostic.Severity.ERROR),
                reporter.count(Diagnostic.Severity.WARNING),
                reporter.count(Diagnostic.Severity.INFO)));

        // ------------------------------------------------ output
        PrintStream console = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        console.print(out);
        Path report = Paths.get("output", "analysis-report.txt");
        Files.createDirectories(report.getParent());
        Files.writeString(report, out.toString(), StandardCharsets.UTF_8);
        console.println("\nReport saved to " + report.toAbsolutePath());
    }

    private static List<Path> files(Path root, String ext) throws IOException {
        try (Stream<Path> s = Files.walk(root)) {
            return s.filter(p -> p.toString().endsWith(ext)).sorted().toList();
        }
    }

    private static void section(StringBuilder out, String title) {
        String line = "=".repeat(100);
        out.append('\n').append(line).append('\n').append("  ").append(title).append('\n').append(line).append('\n');
    }

    /** Shows the first tokens produced by the lexer (the Lexer phase output). */
    private static void tokens(StringBuilder out, Lexer lexer) {
        List<? extends Token> tokens = Parsers.tokens(lexer);
        out.append("--- TOKENS (first ").append(Math.min(TOKENS_TO_SHOW, tokens.size()))
           .append(" of ").append(tokens.size()).append(") ---\n");
        for (int i = 0; i < Math.min(TOKENS_TO_SHOW, tokens.size()); i++) {
            Token t = tokens.get(i);
            String text = t.getText().replace("\n", "\\n").replace("\r", "");
            if (text.length() > 45) text = text.substring(0, 42) + "...";
            out.append(String.format("  line %-4d %-18s '%s'%n", t.getLine(),
                    lexer.getVocabulary().getSymbolicName(t.getType()), text));
        }
    }
}
