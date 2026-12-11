package com.compiler.builder;

import com.compiler.ast.thymeleaf.*;
import com.compiler.thymeleaf.ThymeleafParser;
import com.compiler.thymeleaf.ThymeleafParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

/** Converts a Thymeleaf expression parse tree into the Thymeleaf AST. */
public class ThymeleafASTBuilder extends ThymeleafParserBaseVisitor<TNode> {

    private final int baseLine;   // line of the attribute inside the HTML file

    public ThymeleafASTBuilder(int baseLine) {
        this.baseLine = baseLine;
    }

    private int line(ParserRuleContext ctx) {
        return baseLine + ctx.getStart().getLine() - 1;
    }

    private List<TNode> list(List<? extends ParserRuleContext> ctxs) {
        List<TNode> out = new ArrayList<>();
        for (ParserRuleContext c : ctxs) out.add(visit(c));
        return out;
    }

    // ---------- entry rules ----------

    @Override public TNode visitExpressionEntry(ThymeleafParser.ExpressionEntryContext ctx) {
        return visit(ctx.expression());
    }

    @Override public TNode visitEachEntry(ThymeleafParser.EachEntryContext ctx) {
        List<TerminalNode> ids = ctx.IDENTIFIER();
        return new TEach(line(ctx), ids.get(0).getText(), ids.size() > 1 ? ids.get(1).getText() : null,
                visit(ctx.expression()));
    }

    @Override public TNode visitAssignmentsEntry(ThymeleafParser.AssignmentsEntryContext ctx) {
        List<TAssignment> list = new ArrayList<>();
        for (ThymeleafParser.AssignmentContext a : ctx.assignment()) {
            list.add(new TAssignment(line(a), a.IDENTIFIER().getText(), visit(a.expression())));
        }
        return new TAssignments(line(ctx), list);
    }

    @Override public TNode visitFragmentDefEntry(ThymeleafParser.FragmentDefEntryContext ctx) {
        List<TerminalNode> ids = ctx.IDENTIFIER();
        List<String> params = new ArrayList<>();
        for (int i = 1; i < ids.size(); i++) params.add(ids.get(i).getText());
        return new TFragmentDef(line(ctx), ids.get(0).getText(), params);
    }

    @Override public TNode visitFragmentRefEntry(ThymeleafParser.FragmentRefEntryContext ctx) {
        return ctx.fragmentExpr() != null ? visit(ctx.fragmentExpr()) : visit(ctx.fragmentSpec());
    }

    // ---------- operators ----------

    @Override public TNode visitPrimaryExpr(ThymeleafParser.PrimaryExprContext ctx) { return visit(ctx.primary()); }

    @Override public TNode visitUnaryExpr(ThymeleafParser.UnaryExprContext ctx) {
        return new TUnary(line(ctx), ctx.op.getText(), visit(ctx.expression()));
    }

    @Override public TNode visitBinaryExpr(ThymeleafParser.BinaryExprContext ctx) {
        return new TBinary(line(ctx), ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override public TNode visitElvisExpr(ThymeleafParser.ElvisExprContext ctx) {
        return new TConditional(line(ctx), true, visit(ctx.expression(0)), visit(ctx.expression(1)), null);
    }

    @Override public TNode visitConditionalExpr(ThymeleafParser.ConditionalExprContext ctx) {
        return new TConditional(line(ctx), false, visit(ctx.expression(0)), visit(ctx.expression(1)),
                ctx.expression().size() > 2 ? visit(ctx.expression(2)) : null);
    }

    @Override public TNode visitPrimary(ThymeleafParser.PrimaryContext ctx) {
        if (ctx.NO_OP() != null) return new TNoOp(line(ctx));
        if (ctx.expression() != null) return visit(ctx.expression());
        return visit(ctx.getChild(0));
    }

    // ---------- the five expression types ----------

    @Override public TNode visitVariableExpr(ThymeleafParser.VariableExprContext ctx) {
        return new TVariableExpr(line(ctx), visit(ctx.expression()));
    }

    @Override public TNode visitSelectionExpr(ThymeleafParser.SelectionExprContext ctx) {
        return new TSelectionExpr(line(ctx), visit(ctx.expression()));
    }

    @Override public TNode visitMessageExpr(ThymeleafParser.MessageExprContext ctx) {
        List<TNode> args = ctx.expressionList() != null ? list(ctx.expressionList().expression()) : List.of();
        return new TMessageExpr(line(ctx), ctx.messageKey().getText(), args);
    }

    @Override public TNode visitLinkExpr(ThymeleafParser.LinkExprContext ctx) {
        StringBuilder url = new StringBuilder();
        List<TNode> urlExprs = new ArrayList<>();
        if (ctx.variableExpr() != null) {
            url.append(ctx.variableExpr().getText());
            urlExprs.add(visit(ctx.variableExpr()));
        }
        for (ThymeleafParser.UrlPartContext p : ctx.urlPart()) {
            url.append(p.getText());
            if (p.variableExpr() != null) urlExprs.add(visit(p.variableExpr()));
        }
        TLinkExpr link = new TLinkExpr(line(ctx), url.toString(), urlExprs);
        if (ctx.linkParams() != null) {
            for (ThymeleafParser.LinkParamContext lp : ctx.linkParams().linkParam()) {
                link.params.put(lp.IDENTIFIER().getText(), visit(lp.expression()));
            }
        }
        return link;
    }

    @Override public TNode visitFragmentExpr(ThymeleafParser.FragmentExprContext ctx) {
        return visit(ctx.fragmentSpec());
    }

    @Override public TNode visitFragmentSpec(ThymeleafParser.FragmentSpecContext ctx) {
        String selector = null;
        List<TNode> args = new ArrayList<>();
        ThymeleafParser.FragmentSelectorContext fs = ctx.fragmentSelector();
        if (fs != null) {
            selector = fs.IDENTIFIER().getText();
            if (fs.fragmentArgs() != null) {
                for (ThymeleafParser.FragmentArgContext a : fs.fragmentArgs().fragmentArg()) args.add(visit(a.expression()));
            }
        }
        return new TFragmentExpr(line(ctx), ctx.templateName().getText(), selector, args);
    }

    @Override public TNode visitSubstitution(ThymeleafParser.SubstitutionContext ctx) {
        List<TNode> parts = new ArrayList<>();
        for (ThymeleafParser.SubstPartContext p : ctx.substPart()) {
            if (p.SUBST_TEXT() != null) parts.add(new TText(line(p), p.getText()));
            else parts.add(visit(p.getChild(0)));
        }
        return new TSubstitution(line(ctx), parts);
    }

    @Override public TNode visitLiteral(ThymeleafParser.LiteralContext ctx) {
        return new TLiteral(line(ctx), ctx.getText());
    }

    @Override public TNode visitPath(ThymeleafParser.PathContext ctx) {
        String root = ctx.IDENTIFIER() != null ? ctx.IDENTIFIER().getText() : "this";
        List<TNode> args = new ArrayList<>();
        for (ThymeleafParser.PathSuffixContext s : ctx.pathSuffix()) {
            if (s instanceof ThymeleafParser.CallSuffixContext c && c.expressionList() != null) {
                args.addAll(list(c.expressionList().expression()));
            } else if (s instanceof ThymeleafParser.IndexSuffixContext ix) {
                args.add(visit(ix.expression()));
            }
        }
        return new TPath(line(ctx), root, ctx.HASH() != null, ctx.getText(), args);
    }

    @Override
    public TNode visitChildren(org.antlr.v4.runtime.tree.RuleNode node) {
        // default: first child that produces a node
        for (int i = 0; i < node.getChildCount(); i++) {
            ParseTree c = node.getChild(i);
            TNode r = c.accept(this);
            if (r != null) return r;
        }
        return null;
    }
}
