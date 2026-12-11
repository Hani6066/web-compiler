package com.compiler.builder;

import com.compiler.ast.java.*;
import com.compiler.java.JavaParser;
import com.compiler.java.JavaParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts the ANTLR parse tree of a Java file into the Java AST.
 * Statements and expressions use the generated visitor (one method per
 * labelled alternative); declarations use helper methods because one
 * declaration such as "int a, b;" produces several AST nodes.
 */
public class JavaASTBuilder extends JavaParserBaseVisitor<JNode> {

    private final String fileName;

    public JavaASTBuilder(String fileName) {
        this.fileName = fileName;
    }

    private static int line(ParserRuleContext ctx) {
        return ctx.getStart().getLine();
    }

    // ===================== Declarations =====================

    @Override
    public JNode visitCompilationUnit(JavaParser.CompilationUnitContext ctx) {
        String pkg = ctx.packageDecl() != null ? ctx.packageDecl().qualifiedName().getText() : "(default)";
        List<JImport> imports = new ArrayList<>();
        for (JavaParser.ImportDeclContext im : ctx.importDecl()) {
            imports.add(new JImport(line(im), im.qualifiedName().getText(), im.STATIC() != null, im.STAR() != null));
        }
        List<JClassDecl> types = new ArrayList<>();
        for (JavaParser.TypeDeclContext td : ctx.typeDecl()) {
            if (td instanceof JavaParser.ClassTypeDeclContext c) {
                types.add(buildClass(c.modifier(), c.classDecl()));
            } else if (td instanceof JavaParser.InterfaceTypeDeclContext i) {
                types.add(buildInterface(i.modifier(), i.interfaceDecl()));
            }
        }
        return new JCompilationUnit(line(ctx), fileName, pkg, imports, types);
    }

    private List<String> modifierNames(List<JavaParser.ModifierContext> mods) {
        List<String> list = new ArrayList<>();
        for (JavaParser.ModifierContext m : mods) if (m.annotation() == null) list.add(m.getText());
        return list;
    }

    private List<JAnnotation> annotations(List<JavaParser.ModifierContext> mods) {
        List<JAnnotation> list = new ArrayList<>();
        for (JavaParser.ModifierContext m : mods) if (m.annotation() != null) list.add(buildAnnotation(m.annotation()));
        return list;
    }

    private JAnnotation buildAnnotation(JavaParser.AnnotationContext ctx) {
        JAnnotation a = new JAnnotation(line(ctx), ctx.qualifiedName().getText());
        if (ctx.elementValuePairs() != null) {
            for (JavaParser.ElementValuePairContext p : ctx.elementValuePairs().elementValuePair()) {
                a.arguments.put(p.IDENTIFIER().getText(), buildElementValue(p.elementValue()));
            }
        } else if (ctx.elementValue() != null) {
            a.arguments.put("value", buildElementValue(ctx.elementValue()));
        }
        return a;
    }

    private JExpression buildElementValue(JavaParser.ElementValueContext ctx) {
        if (ctx.expression() != null) return expr(ctx.expression());
        if (ctx.annotation() != null) return new JName(line(ctx), ctx.annotation().getText());
        List<JExpression> items = new ArrayList<>();
        for (JavaParser.ElementValueContext ev : ctx.elementValue()) items.add(buildElementValue(ev));
        return new JArrayInit(line(ctx), items);
    }

    private List<String> typeList(JavaParser.TypeListContext ctx) {
        List<String> list = new ArrayList<>();
        if (ctx != null) for (JavaParser.TypeContext t : ctx.type()) list.add(t.getText());
        return list;
    }

    private JClassDecl buildClass(List<JavaParser.ModifierContext> mods, JavaParser.ClassDeclContext ctx) {
        JClassDecl cls = new JClassDecl(line(ctx), JClassDecl.Kind.CLASS, ctx.IDENTIFIER().getText(),
                modifierNames(mods), annotations(mods),
                ctx.type() != null ? ctx.type().getText() : null, typeList(ctx.typeList()));
        buildMembers(cls, ctx.classBody());
        return cls;
    }

    private JClassDecl buildInterface(List<JavaParser.ModifierContext> mods, JavaParser.InterfaceDeclContext ctx) {
        JClassDecl cls = new JClassDecl(line(ctx), JClassDecl.Kind.INTERFACE, ctx.IDENTIFIER().getText(),
                modifierNames(mods), annotations(mods), null, typeList(ctx.typeList()));
        buildMembers(cls, ctx.classBody());
        return cls;
    }

    private void buildMembers(JClassDecl cls, JavaParser.ClassBodyContext body) {
        for (JavaParser.MemberContext m : body.member()) {
            if (m instanceof JavaParser.FieldMemberContext f) {
                JavaParser.FieldDeclContext fd = f.fieldDecl();
                for (JavaParser.VarDeclaratorContext v : fd.varDeclarators().varDeclarator()) {
                    cls.members.add(new JFieldDecl(line(v), modifierNames(f.modifier()), annotations(f.modifier()),
                            fd.type().getText(), v.IDENTIFIER().getText(),
                            v.expression() != null ? expr(v.expression()) : null));
                }
            } else if (m instanceof JavaParser.MethodMemberContext mm) {
                JavaParser.MethodDeclContext md = mm.methodDecl();
                String ret = md.VOID() != null ? "void" : md.type().getText();
                cls.members.add(new JMethodDecl(line(md), false, modifierNames(mm.modifier()), annotations(mm.modifier()),
                        ret, md.IDENTIFIER().getText(), params(md.formalParams()), typeList(md.typeList()),
                        md.block() != null ? block(md.block()) : null));
            } else if (m instanceof JavaParser.ConstructorMemberContext cm) {
                JavaParser.ConstructorDeclContext cd = cm.constructorDecl();
                cls.members.add(new JMethodDecl(line(cd), true, modifierNames(cm.modifier()), annotations(cm.modifier()),
                        null, cd.IDENTIFIER().getText(), params(cd.formalParams()), typeList(cd.typeList()),
                        block(cd.block())));
            }
        }
    }

    private List<JParam> params(JavaParser.FormalParamsContext ctx) {
        List<JParam> list = new ArrayList<>();
        for (JavaParser.FormalParamContext p : ctx.formalParam()) {
            String type = p.type().getText() + (p.ELLIPSIS() != null ? "..." : "");
            list.add(new JParam(line(p), annotations(p.modifier()), type, p.IDENTIFIER().getText()));
        }
        return list;
    }

    // ===================== Statements =====================

    private JBlock block(JavaParser.BlockContext ctx) {
        List<JStatement> list = new ArrayList<>();
        for (JavaParser.StatementContext s : ctx.statement()) list.addAll(statements(s));
        return new JBlock(line(ctx), list);
    }

    /** A local variable statement "int a = 1, b;" gives several AST statements. */
    private List<JStatement> statements(JavaParser.StatementContext ctx) {
        if (ctx instanceof JavaParser.LocalVarStmtContext lv) {
            List<JStatement> list = new ArrayList<>();
            for (JavaParser.VarDeclaratorContext v : lv.varDeclarators().varDeclarator()) {
                list.add(new JLocalVarDecl(line(v), lv.type().getText(), v.IDENTIFIER().getText(),
                        v.expression() != null ? expr(v.expression()) : null));
            }
            return list;
        }
        return List.of(stmt(ctx));
    }

    /** Single statement (a multi-variable declaration is wrapped in a block). */
    private JStatement stmt(JavaParser.StatementContext ctx) {
        if (ctx == null) return null;
        if (ctx instanceof JavaParser.LocalVarStmtContext) return new JBlock(line(ctx), statements(ctx));
        return (JStatement) visit(ctx);
    }

    @Override public JNode visitBlockStmt(JavaParser.BlockStmtContext ctx) { return block(ctx.block()); }

    @Override public JNode visitIfStmt(JavaParser.IfStmtContext ctx) {
        return new JIf(line(ctx), expr(ctx.expression()), stmt(ctx.statement(0)),
                ctx.statement().size() > 1 ? stmt(ctx.statement(1)) : null);
    }

    @Override public JNode visitForStmt(JavaParser.ForStmtContext ctx) {
        List<JNode> init = new ArrayList<>();
        JavaParser.ForInitContext fi = ctx.forInit();
        if (fi != null) {
            if (fi.type() != null) {
                for (JavaParser.VarDeclaratorContext v : fi.varDeclarators().varDeclarator()) {
                    init.add(new JLocalVarDecl(line(v), fi.type().getText(), v.IDENTIFIER().getText(),
                            v.expression() != null ? expr(v.expression()) : null));
                }
            } else {
                init.addAll(exprList(fi.expressionList()));
            }
        }
        return new JFor(line(ctx), init, ctx.expression() != null ? expr(ctx.expression()) : null,
                exprList(ctx.expressionList()), stmt(ctx.statement()));
    }

    @Override public JNode visitForEachStmt(JavaParser.ForEachStmtContext ctx) {
        return new JForEach(line(ctx), ctx.type().getText(), ctx.IDENTIFIER().getText(),
                expr(ctx.expression()), stmt(ctx.statement()));
    }

    @Override public JNode visitWhileStmt(JavaParser.WhileStmtContext ctx) {
        return new JWhile(line(ctx), expr(ctx.expression()), stmt(ctx.statement()));
    }

    @Override public JNode visitReturnStmt(JavaParser.ReturnStmtContext ctx) {
        return new JReturn(line(ctx), ctx.expression() != null ? expr(ctx.expression()) : null);
    }

    @Override public JNode visitThrowStmt(JavaParser.ThrowStmtContext ctx) {
        return new JThrow(line(ctx), expr(ctx.expression()));
    }

    @Override public JNode visitTryStmt(JavaParser.TryStmtContext ctx) {
        List<JCatch> catches = new ArrayList<>();
        for (JavaParser.CatchClauseContext c : ctx.catchClause()) {
            List<String> types = new ArrayList<>();
            for (JavaParser.TypeContext t : c.type()) types.add(t.getText());
            catches.add(new JCatch(line(c), types, c.IDENTIFIER().getText(), block(c.block())));
        }
        JBlock fin = ctx.block().size() > 1 ? block(ctx.block(1)) : null;
        return new JTry(line(ctx), block(ctx.block(0)), catches, fin);
    }

    @Override public JNode visitBreakStmt(JavaParser.BreakStmtContext ctx) { return new JSimpleStmt(line(ctx), "break"); }
    @Override public JNode visitContinueStmt(JavaParser.ContinueStmtContext ctx) { return new JSimpleStmt(line(ctx), "continue"); }
    @Override public JNode visitEmptyStmt(JavaParser.EmptyStmtContext ctx) { return new JSimpleStmt(line(ctx), ";"); }
    @Override public JNode visitExprStmt(JavaParser.ExprStmtContext ctx) { return new JExprStmt(line(ctx), expr(ctx.expression())); }

    // ===================== Expressions =====================

    private JExpression expr(ParserRuleContext ctx) {
        return (JExpression) visit(ctx);
    }

    private List<JExpression> exprList(JavaParser.ExpressionListContext ctx) {
        List<JExpression> list = new ArrayList<>();
        if (ctx != null) for (JavaParser.ExpressionContext e : ctx.expression()) list.add(expr(e));
        return list;
    }

    private List<JExpression> args(JavaParser.ArgumentsContext ctx) {
        return exprList(ctx.expressionList());
    }

    @Override public JNode visitPrimaryExpr(JavaParser.PrimaryExprContext ctx) { return visit(ctx.primary()); }

    @Override public JNode visitMethodCallExpr(JavaParser.MethodCallExprContext ctx) {
        return new JMethodCall(line(ctx), expr(ctx.expression()), ctx.IDENTIFIER().getText(), args(ctx.arguments()));
    }

    @Override public JNode visitFieldAccessExpr(JavaParser.FieldAccessExprContext ctx) {
        return new JFieldAccess(line(ctx), expr(ctx.expression()), ctx.IDENTIFIER().getText());
    }

    @Override public JNode visitClassLiteralExpr(JavaParser.ClassLiteralExprContext ctx) {
        return new JClassLiteral(line(ctx), expr(ctx.expression()));
    }

    @Override public JNode visitArrayAccessExpr(JavaParser.ArrayAccessExprContext ctx) {
        return new JArrayAccess(line(ctx), expr(ctx.expression(0)), expr(ctx.expression(1)));
    }

    @Override public JNode visitMethodRefExpr(JavaParser.MethodRefExprContext ctx) {
        String name = ctx.IDENTIFIER() != null ? ctx.IDENTIFIER().getText() : "new";
        return new JMethodRef(line(ctx), expr(ctx.expression()), name);
    }

    @Override public JNode visitPostfixExpr(JavaParser.PostfixExprContext ctx) {
        return new JUnary(line(ctx), ctx.op.getText(), expr(ctx.expression()), true);
    }

    @Override public JNode visitUnaryExpr(JavaParser.UnaryExprContext ctx) {
        return new JUnary(line(ctx), ctx.op.getText(), expr(ctx.expression()), false);
    }

    @Override public JNode visitBinaryExpr(JavaParser.BinaryExprContext ctx) {
        return new JBinary(line(ctx), ctx.op.getText(), expr(ctx.expression(0)), expr(ctx.expression(1)));
    }

    @Override public JNode visitInstanceOfExpr(JavaParser.InstanceOfExprContext ctx) {
        return new JInstanceOf(line(ctx), expr(ctx.expression()), ctx.type().getText());
    }

    @Override public JNode visitTernaryExpr(JavaParser.TernaryExprContext ctx) {
        return new JTernary(line(ctx), expr(ctx.expression(0)), expr(ctx.expression(1)), expr(ctx.expression(2)));
    }

    @Override public JNode visitAssignExpr(JavaParser.AssignExprContext ctx) {
        return new JAssign(line(ctx), ctx.op.getText(), expr(ctx.expression(0)), expr(ctx.expression(1)));
    }

    @Override public JNode visitLambdaExpr(JavaParser.LambdaExprContext ctx) {
        List<String> params = new ArrayList<>();
        for (TerminalNode id : ctx.lambdaParams().IDENTIFIER()) params.add(id.getText());
        JNode body = ctx.block() != null ? block(ctx.block()) : expr(ctx.expression());
        return new JLambda(line(ctx), params, body);
    }

    // ----- primaries -----

    @Override public JNode visitParenPrimary(JavaParser.ParenPrimaryContext ctx) { return expr(ctx.expression()); }
    @Override public JNode visitThisPrimary(JavaParser.ThisPrimaryContext ctx) { return new JName(line(ctx), "this"); }
    @Override public JNode visitSuperPrimary(JavaParser.SuperPrimaryContext ctx) { return new JName(line(ctx), "super"); }
    @Override public JNode visitNamePrimary(JavaParser.NamePrimaryContext ctx) { return new JName(line(ctx), ctx.IDENTIFIER().getText()); }

    @Override public JNode visitCallPrimary(JavaParser.CallPrimaryContext ctx) {
        return new JMethodCall(line(ctx), null, ctx.IDENTIFIER().getText(), args(ctx.arguments()));
    }

    @Override public JNode visitNewObjectPrimary(JavaParser.NewObjectPrimaryContext ctx) {
        return new JNew(line(ctx), ctx.classType().getText(), args(ctx.arguments()), false);
    }

    @Override public JNode visitNewArrayPrimary(JavaParser.NewArrayPrimaryContext ctx) {
        String type = ctx.classType() != null ? ctx.classType().getText() : ctx.primitiveType().getText();
        List<JExpression> dims = new ArrayList<>();
        for (JavaParser.ExpressionContext e : ctx.expression()) dims.add(expr(e));
        return new JNew(line(ctx), type, dims, true);
    }

    @Override public JNode visitLiteralPrimary(JavaParser.LiteralPrimaryContext ctx) {
        JavaParser.LiteralContext l = ctx.literal();
        JLiteral.Kind kind;
        if (l.INT_LITERAL() != null) kind = JLiteral.Kind.INT;
        else if (l.FLOAT_LITERAL() != null) kind = JLiteral.Kind.FLOAT;
        else if (l.STRING_LITERAL() != null) kind = JLiteral.Kind.STRING;
        else if (l.CHAR_LITERAL() != null) kind = JLiteral.Kind.CHAR;
        else if (l.NULL() != null) kind = JLiteral.Kind.NULL;
        else kind = JLiteral.Kind.BOOLEAN;
        return new JLiteral(line(ctx), kind, l.getText());
    }
}
