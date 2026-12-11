package com.compiler.builder;

import com.compiler.ast.css.*;
import com.compiler.css.CSSParser;
import com.compiler.css.CSSParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.Interval;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.ArrayList;
import java.util.List;

/** Converts a CSS parse tree into the CSS AST. */
public class CSSASTBuilder extends CSSParserBaseVisitor<CNode> {

    private final String fileName;
    private final int lineOffset;

    public CSSASTBuilder(String fileName, int lineOffset) {
        this.fileName = fileName;
        this.lineOffset = lineOffset;
    }

    private int line(ParserRuleContext ctx) {
        return ctx.getStart().getLine() + lineOffset;
    }

    /** Original source text of a rule (keeps the spaces). */
    private static String source(ParserRuleContext ctx) {
        Token start = ctx.getStart(), stop = ctx.getStop();
        if (stop == null || stop.getStopIndex() < start.getStartIndex()) return "";
        return start.getInputStream().getText(Interval.of(start.getStartIndex(), stop.getStopIndex()))
                .replaceAll("\\s+", " ").trim();
    }

    private List<CNode> statements(List<CSSParser.StatementContext> list) {
        List<CNode> out = new ArrayList<>();
        for (CSSParser.StatementContext s : list) out.add(visit(s.getChild(0)));
        return out;
    }

    @Override public CNode visitStylesheet(CSSParser.StylesheetContext ctx) {
        return new CStylesheet(line(ctx), fileName, statements(ctx.statement()));
    }

    @Override public CNode visitRuleSet(CSSParser.RuleSetContext ctx) {
        List<CSelector> selectors = new ArrayList<>();
        for (CSSParser.SelectorContext s : ctx.selectorList().selector()) selectors.add(buildSelector(s));
        return new CRuleSet(line(ctx), selectors, declarations(ctx.declarationBlock()));
    }

    /**
     * Whitespace is skipped by the lexer, so a descendant combinator
     * ("nav a") is detected when two simple selectors are not adjacent
     * in the source text; "a.btn" has no gap -> same compound selector.
     */
    private CSelector buildSelector(CSSParser.SelectorContext ctx) {
        List<CSimpleSelector> parts = new ArrayList<>();
        String pendingCombinator = null;
        Token prevStop = null;
        for (ParseTree child : ctx.children) {
            if (child instanceof CSSParser.CombinatorContext c) {
                pendingCombinator = c.getText();
            } else if (child instanceof CSSParser.SimpleSelectorContext ss) {
                String comb = pendingCombinator;
                if (comb == null && prevStop != null
                        && ss.getStart().getStartIndex() > prevStop.getStopIndex() + 1) {
                    comb = "descendant";
                }
                parts.add(simple(ss, comb));
                pendingCombinator = null;
                prevStop = ss.getStop();
            }
        }
        return new CSelector(line(ctx), source(ctx), parts);
    }

    private CSimpleSelector simple(CSSParser.SimpleSelectorContext ctx, String comb) {
        int ln = line(ctx);
        if (ctx instanceof CSSParser.TypeSelectorContext t)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.ELEMENT, t.IDENT().getText(), comb);
        if (ctx instanceof CSSParser.UniversalSelectorContext)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.UNIVERSAL, "*", comb);
        if (ctx instanceof CSSParser.ClassSelectorContext c)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.CLASS, c.IDENT().getText(), comb);
        if (ctx instanceof CSSParser.IdSelectorContext i)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.ID, i.HASH().getText().substring(1), comb);
        if (ctx instanceof CSSParser.AttributeSelectorContext)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.ATTRIBUTE, ctx.getText(), comb);
        if (ctx instanceof CSSParser.PseudoElementSelectorContext)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.PSEUDO_ELEMENT, ctx.getText(), comb);
        if (ctx instanceof CSSParser.KeyframeSelectorContext)
            return new CSimpleSelector(ln, CSimpleSelector.Kind.KEYFRAME, ctx.getText(), comb);
        return new CSimpleSelector(ln, CSimpleSelector.Kind.PSEUDO_CLASS, ctx.getText(), comb);
    }

    private List<CDeclaration> declarations(CSSParser.DeclarationBlockContext ctx) {
        List<CDeclaration> list = new ArrayList<>();
        for (CSSParser.DeclarationContext d : ctx.declarationList().declaration()) {
            List<String> vars = new ArrayList<>();
            collectVars(d.value(), vars);
            list.add(new CDeclaration(line(d), d.IDENT().getText(), source(d.value()), d.IMPORTANT() != null, vars));
        }
        return list;
    }

    /** Finds var(--name) references inside a value. */
    private void collectVars(CSSParser.ValueContext value, List<String> out) {
        for (CSSParser.TermContext t : value.term()) {
            CSSParser.FunctionContext f = t.function();
            if (f == null || f.value() == null) continue;
            if (f.FUNCTION().getText().equalsIgnoreCase("var(")) {
                out.add(f.value().term(0).getText());
            }
            collectVars(f.value(), out);
        }
    }

    @Override public CNode visitSimpleAtRule(CSSParser.SimpleAtRuleContext ctx) {
        return new CAtRule(line(ctx), ctx.AT_KEYWORD().getText(), source(ctx.prelude()), List.of());
    }

    @Override public CNode visitNestedAtRule(CSSParser.NestedAtRuleContext ctx) {
        return new CAtRule(line(ctx), ctx.AT_KEYWORD().getText(), source(ctx.prelude()), statements(ctx.statement()));
    }

    @Override public CNode visitBlockAtRule(CSSParser.BlockAtRuleContext ctx) {
        return new CAtRule(line(ctx), ctx.AT_KEYWORD().getText(), source(ctx.prelude()),
                new ArrayList<>(declarations(ctx.declarationBlock())));
    }
}
