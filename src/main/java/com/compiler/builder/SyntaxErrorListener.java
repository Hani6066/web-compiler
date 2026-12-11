package com.compiler.builder;

import com.compiler.semantic.ErrorReporter;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/** Sends lexical and syntax errors of ANTLR to the ErrorReporter. */
public class SyntaxErrorListener extends BaseErrorListener {

    private final ErrorReporter reporter;
    private final String file;
    private final int lineOffset;

    public SyntaxErrorListener(ErrorReporter reporter, String file, int lineOffset) {
        this.reporter = reporter;
        this.file = file;
        this.lineOffset = lineOffset;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
                            int charPositionInLine, String msg, RecognitionException e) {
        String phase = recognizer instanceof Lexer ? "LEXER" : "PARSER";
        reporter.error(phase, file, line + lineOffset, "col " + charPositionInLine + ": " + msg);
    }
}
