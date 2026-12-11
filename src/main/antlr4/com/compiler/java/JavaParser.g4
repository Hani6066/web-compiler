/*
 * JavaParser: Syntax rules for the subset of Java used in Spring Boot.
 * Supports annotations (@Controller, @GetMapping("/x"), ...), generics,
 * classes, interfaces, fields, methods, constructors, statements,
 * lambdas and method references.
 */
parser grammar JavaParser;

options { tokenVocab = JavaLexer; }

compilationUnit
    : packageDecl? importDecl* typeDecl* EOF
    ;

packageDecl : PACKAGE qualifiedName SEMI ;

importDecl  : IMPORT STATIC? qualifiedName (DOT STAR)? SEMI ;

typeDecl
    : modifier* classDecl        # classTypeDecl
    | modifier* interfaceDecl    # interfaceTypeDecl
    | SEMI                       # emptyTypeDecl
    ;

modifier
    : annotation
    | PUBLIC | PRIVATE | PROTECTED | STATIC | FINAL | ABSTRACT
    ;

// ---------- Annotations (core of Spring Boot) ----------
annotation
    : AT qualifiedName ( LPAREN ( elementValuePairs | elementValue )? RPAREN )?
    ;

elementValuePairs : elementValuePair (COMMA elementValuePair)* ;
elementValuePair  : IDENTIFIER ASSIGN elementValue ;

elementValue
    : expression
    | annotation
    | LBRACE (elementValue (COMMA elementValue)*)? COMMA? RBRACE
    ;

// ---------- Classes / Interfaces ----------
classDecl
    : CLASS IDENTIFIER typeParams? (EXTENDS type)? (IMPLEMENTS typeList)? classBody
    ;

interfaceDecl
    : INTERFACE IDENTIFIER typeParams? (EXTENDS typeList)? classBody
    ;

classBody : LBRACE member* RBRACE ;

member
    : modifier* fieldDecl          # fieldMember
    | modifier* methodDecl         # methodMember
    | modifier* constructorDecl    # constructorMember
    | SEMI                         # emptyMember
    ;

fieldDecl       : type varDeclarators SEMI ;
varDeclarators  : varDeclarator (COMMA varDeclarator)* ;
varDeclarator   : IDENTIFIER (ASSIGN expression)? ;

methodDecl
    : typeParams? (type | VOID) IDENTIFIER formalParams (THROWS typeList)? (block | SEMI)
    ;

constructorDecl
    : IDENTIFIER formalParams (THROWS typeList)? block
    ;

formalParams : LPAREN (formalParam (COMMA formalParam)*)? RPAREN ;
formalParam  : modifier* type ELLIPSIS? IDENTIFIER ;

// ---------- Types ----------
type
    : (primitiveType | classType) (LBRACK RBRACK)*
    ;

primitiveType
    : INT_T | LONG_T | DOUBLE_T | FLOAT_T | BOOLEAN_T | CHAR_T | BYTE_T | SHORT_T
    ;

classType  : qualifiedName typeArgs? ;
typeArgs   : LT (typeArg (COMMA typeArg)*)? GT ;      // also matches the diamond <>
typeArg    : QUESTION ((EXTENDS | SUPER) type)? | type ;
typeParams : LT IDENTIFIER (COMMA IDENTIFIER)* GT ;
typeList   : type (COMMA type)* ;

qualifiedName : IDENTIFIER (DOT IDENTIFIER)* ;

// ---------- Statements ----------
block : LBRACE statement* RBRACE ;

statement
    : block                                                            # blockStmt
    | FINAL? type varDeclarators SEMI                                  # localVarStmt
    | IF LPAREN expression RPAREN statement (ELSE statement)?          # ifStmt
    | FOR LPAREN forInit? SEMI expression? SEMI expressionList? RPAREN statement   # forStmt
    | FOR LPAREN FINAL? type IDENTIFIER COLON expression RPAREN statement          # forEachStmt
    | WHILE LPAREN expression RPAREN statement                         # whileStmt
    | RETURN expression? SEMI                                          # returnStmt
    | THROW expression SEMI                                            # throwStmt
    | TRY block catchClause* (FINALLY block)?                          # tryStmt
    | BREAK SEMI                                                       # breakStmt
    | CONTINUE SEMI                                                    # continueStmt
    | expression SEMI                                                  # exprStmt
    | SEMI                                                             # emptyStmt
    ;

forInit
    : type varDeclarators
    | expressionList
    ;

catchClause : CATCH LPAREN type (BITOR type)* IDENTIFIER RPAREN block ;

expressionList : expression (COMMA expression)* ;

// ---------- Expressions (ordered by precedence, highest first) ----------
expression
    : primary                                                      # primaryExpr
    | expression DOT IDENTIFIER arguments                          # methodCallExpr
    | expression DOT IDENTIFIER                                    # fieldAccessExpr
    | expression DOT CLASS                                         # classLiteralExpr
    | expression LBRACK expression RBRACK                          # arrayAccessExpr
    | expression COLONCOLON (IDENTIFIER | NEW)                     # methodRefExpr
    | expression op=(INC | DEC)                                    # postfixExpr
    | op=(PLUS | MINUS | INC | DEC | BANG) expression              # unaryExpr
    | expression op=(STAR | DIV | MOD) expression                  # binaryExpr
    | expression op=(PLUS | MINUS) expression                      # binaryExpr
    | expression op=(LT | GT | LE | GE) expression                 # binaryExpr
    | expression INSTANCEOF type                                   # instanceOfExpr
    | expression op=(EQ | NE) expression                           # binaryExpr
    | expression op=AND expression                                 # binaryExpr
    | expression op=OR expression                                  # binaryExpr
    | <assoc=right> expression QUESTION expression COLON expression    # ternaryExpr
    | <assoc=right> expression op=(ASSIGN | ADD_ASSIGN | SUB_ASSIGN) expression # assignExpr
    | lambdaParams ARROW (expression | block)                      # lambdaExpr
    ;

primary
    : LPAREN expression RPAREN                       # parenPrimary
    | THIS                                           # thisPrimary
    | SUPER                                          # superPrimary
    | literal                                        # literalPrimary
    | IDENTIFIER arguments                           # callPrimary
    | IDENTIFIER                                     # namePrimary
    | NEW classType arguments classBody?             # newObjectPrimary
    | NEW (classType | primitiveType) (LBRACK expression RBRACK)+  # newArrayPrimary
    ;

lambdaParams
    : IDENTIFIER
    | LPAREN (IDENTIFIER (COMMA IDENTIFIER)*)? RPAREN
    ;

arguments : LPAREN expressionList? RPAREN ;

literal
    : INT_LITERAL
    | FLOAT_LITERAL
    | STRING_LITERAL
    | CHAR_LITERAL
    | TRUE
    | FALSE
    | NULL
    ;
