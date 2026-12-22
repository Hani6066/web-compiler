package com.compiler.builder;

import com.compiler.ast.css.CStylesheet;
import com.compiler.ast.html.*;
import com.compiler.ast.thymeleaf.TNode;
import com.compiler.html.HTMLParser;
import com.compiler.html.HTMLParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts an HTML parse tree into the HTML AST. On the way it:
 *  - parses every th:* attribute value with the Thymeleaf parser;
 *  - parses Thymeleaf inlining [[${...}]] / [(${...})] in text;
 *  - parses the body of <style> with the CSS parser.
 */
public class HTMLASTBuilder extends HTMLParserBaseVisitor<HNode> {

    private static final Pattern INLINE = Pattern.compile("\\[\\[(.+?)]]|\\[\\((.+?)\\)]");

    private final String fileName;
    private final Parsers parsers;

    public HTMLASTBuilder(String fileName, Parsers parsers) {
        this.fileName = fileName;
        this.parsers = parsers;
    }

    private static int line(ParserRuleContext ctx) {
        return ctx.getStart().getLine();
    }

    @Override public HNode visitHtmlDocument(HTMLParser.HtmlDocumentContext ctx) {
        return new HDocument(line(ctx), fileName, nodes(ctx.node()));
    }

    private List<HNode> nodes(List<HTMLParser.NodeContext> ctxs) {
        List<HNode> list = new ArrayList<>();
        for (HTMLParser.NodeContext n : ctxs) {
            HNode h = buildNode(n);
            if (h != null) list.add(h);
        }
        return list;
    }

    private HNode buildNode(HTMLParser.NodeContext n) {
        if (n.element() != null) return visit(n.element());
        if (n.styleElement() != null) return buildStyle(n.styleElement());
        if (n.scriptElement() != null) {
            String body = n.scriptElement().SCRIPT_BODY().getText();
            return new HScript(line(n), body.substring(0, body.length() - "</script>".length()));
        }
        if (n.HTML_COMMENT() != null) return new HComment(line(n), false, n.getText());
        if (n.DOCTYPE() != null) return new HComment(line(n), true, n.getText());
        String text = n.TEXT().getText();
        if (text.isBlank()) return null;                 // ignore indentation / new lines
        int textLine = n.TEXT().getSymbol().getLine() + leadingNewLines(text);
        return new HText(textLine, text.trim().replaceAll("\\s+", " "),
        inlineExpressions(text, n.TEXT().getSymbol().getLine()));
    }

    private static int leadingNewLines(String s) {
        int count = 0;
        for (char c : s.toCharArray()) {
            if (c == '\n') count++;
            else if (!Character.isWhitespace(c)) break;
        }
        return count;
    }

    private List<TNode> inlineExpressions(String text, int startLine) {
        List<TNode> list = new ArrayList<>();
        Matcher m = INLINE.matcher(text);

        while (m.find()) {
            String expr = m.group(1) != null ? m.group(1) : m.group(2);

            int expressionLine = startLine
                    + (int) text.substring(0, m.start()).chars()
                        .filter(c -> c == '\n').count();

            TNode t = parsers.parseThymeleaf(
                    "inline", expr, fileName, expressionLine);

            if (t != null) list.add(t);
        }

        return list;
    }

    private HNode buildStyle(HTMLParser.StyleElementContext ctx) {
        Token body = ctx.STYLE_BODY().getSymbol();
        String css = body.getText();
        css = css.substring(0, css.length() - "</style>".length());
        CStylesheet sheet = parsers.parseCssText(css, fileName + "<style>", body.getLine() - 1);
        return new HStyle(line(ctx), sheet);
    }

    // ---------- elements ----------

    @Override public HNode visitVoidElement(HTMLParser.VoidElementContext ctx) {
        return new HElement(line(ctx), ctx.VOID_NAME().getText().toLowerCase(), true, attributes(ctx.attribute()));
    }

    @Override public HNode visitSelfClosingElement(HTMLParser.SelfClosingElementContext ctx) {
        return new HElement(line(ctx), ctx.TAG_NAME().getText().toLowerCase(), true, attributes(ctx.attribute()));
    }

    @Override public HNode visitNormalElement(HTMLParser.NormalElementContext ctx) {
        String open = ctx.TAG_NAME().getText().toLowerCase();
        String close = ctx.tagName().getText().toLowerCase();
        if (!open.equals(close)) {
            parsers.reporter().error("PARSER", fileName, ctx.tagName().getStart().getLine(),
                    "closing tag </" + close + "> does not match <" + open + "> opened at line " + line(ctx));
        }
        HElement el = new HElement(line(ctx), open, false, attributes(ctx.attribute()));
        el.children.addAll(nodes(ctx.node()));
        return el;
    }

    private List<HAttribute> attributes(List<HTMLParser.AttributeContext> ctxs) {
        List<HAttribute> list = new ArrayList<>();
        for (HTMLParser.AttributeContext a : ctxs) {
            String name = a.ATTR_NAME().getText().toLowerCase();
            String value = null;
            if (a.attrValue() != null) {
                value = a.attrValue().getText();
                TerminalNode quoted = a.attrValue().ATTR_VALUE();
                if (quoted != null) value = value.substring(1, value.length() - 1);
            }
            HAttribute attr = new HAttribute(line(a), name, value);
            if (attr.isThymeleaf() && value != null && !value.isBlank()) {
                attr.expression = parsers.parseThymeleaf(attr.thName(), value, fileName, line(a.attrValue()));
            }
            list.add(attr);
        }
        return list;
    }
}
