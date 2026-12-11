package com.compiler.builder;

import com.compiler.ast.css.CStylesheet;
import com.compiler.ast.html.HDocument;
import com.compiler.ast.java.JCompilationUnit;
import com.compiler.ast.thymeleaf.TNode;
import com.compiler.css.CSSLexer;
import com.compiler.css.CSSParser;
import com.compiler.html.HTMLLexer;
import com.compiler.html.HTMLParser;
import com.compiler.java.JavaLexer;
import com.compiler.java.JavaParser;
import com.compiler.semantic.ErrorReporter;
import com.compiler.thymeleaf.ThymeleafLexer;
import com.compiler.thymeleaf.ThymeleafParser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.Set;

/**
 * Facade that runs  Lexer -> Parser -> AST builder  for each language.
 */
public class Parsers {

    /** th:* attributes whose value is NOT a normal expression. */
    private static final Set<String> ASSIGNMENT_ATTRS = Set.of("with", "attr", "attrappend", "attrprepend");
    private static final Set<String> FRAGMENT_REF_ATTRS = Set.of("replace", "insert", "include");

    private final ErrorReporter reporter;

    public Parsers(ErrorReporter reporter) {
        this.reporter = reporter;
    }

    public ErrorReporter reporter() {
        return reporter;
    }

    private void listen(Lexer lexer, Parser parser, String file, int lineOffset) {
        SyntaxErrorListener l = new SyntaxErrorListener(reporter, file, lineOffset);
        lexer.removeErrorListeners();
        lexer.addErrorListener(l);
        parser.removeErrorListeners();
        parser.addErrorListener(l);
    }

    // ---------------- Java ----------------
    public JCompilationUnit parseJava(String source, String file) {
        JavaLexer lexer = new JavaLexer(CharStreams.fromString(source, file));
        JavaParser parser = new JavaParser(new CommonTokenStream(lexer));
        listen(lexer, parser, file, 0);
        ParseTree tree = parser.compilationUnit();
        return (JCompilationUnit) new JavaASTBuilder(file).visit(tree);
    }

    // ---------------- HTML + Thymeleaf ----------------
    public HDocument parseHtml(String source, String file) {
        HTMLLexer lexer = new HTMLLexer(CharStreams.fromString(source, file));
        HTMLParser parser = new HTMLParser(new CommonTokenStream(lexer));
        listen(lexer, parser, file, 0);
        ParseTree tree = parser.htmlDocument();
        return (HDocument) new HTMLASTBuilder(file, this).visit(tree);
    }

    /** Parses the value of a th:* attribute, choosing the right entry rule. */
    public TNode parseThymeleaf(String thAttribute, String value, String file, int line) {
        ThymeleafLexer lexer = new ThymeleafLexer(CharStreams.fromString(value));
        ThymeleafParser parser = new ThymeleafParser(new CommonTokenStream(lexer));
        listen(lexer, parser, file + " (th:" + thAttribute + ")", line - 1);
        ParseTree tree;
        if (thAttribute.equals("each")) tree = parser.eachEntry();
        else if (ASSIGNMENT_ATTRS.contains(thAttribute)) tree = parser.assignmentsEntry();
        else if (thAttribute.equals("fragment")) tree = parser.fragmentDefEntry();
        else if (FRAGMENT_REF_ATTRS.contains(thAttribute)) tree = parser.fragmentRefEntry();
        else tree = parser.expressionEntry();
        try {
            return new ThymeleafASTBuilder(line).visit(tree);
        } catch (RuntimeException e) {
            return null;    // syntax error already reported
        }
    }

    // ---------------- CSS ----------------
    public CStylesheet parseCss(String source, String file) {
        return parseCssText(source, file, 0);
    }

    public CStylesheet parseCssText(String source, String file, int lineOffset) {
        CSSLexer lexer = new CSSLexer(CharStreams.fromString(source, file));
        CSSParser parser = new CSSParser(new CommonTokenStream(lexer));
        listen(lexer, parser, file, lineOffset);
        ParseTree tree = parser.stylesheet();
        return (CStylesheet) new CSSASTBuilder(file, lineOffset).visit(tree);
    }

    /** Returns the token stream of a file (used to show the Lexer output). */
    public static java.util.List<? extends Token> tokens(Lexer lexer) {
        lexer.removeErrorListeners();
        return lexer.getAllTokens();
    }
}
