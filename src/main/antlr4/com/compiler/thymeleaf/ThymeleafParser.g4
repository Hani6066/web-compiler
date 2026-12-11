/*
 * ThymeleafParser: Syntax of Thymeleaf Standard Expressions.
 * Different th:* attributes have different syntax, so there are several
 * entry rules; the AST builder chooses one by the attribute name:
 *   th:each       -> eachEntry        (user, stat : ${users})
 *   th:with       -> assignmentsEntry (total=${a + b}, x=1)
 *   th:fragment   -> fragmentDefEntry (header(title))
 *   th:replace / th:insert -> fragmentRefEntry (fragments/layout :: header)
 *   others        -> expressionEntry
 */
parser grammar ThymeleafParser;

options { tokenVocab = ThymeleafLexer; }

// ---------- Entry rules ----------
expressionEntry  : expression EOF ;
eachEntry        : IDENTIFIER (COMMA IDENTIFIER)? COLON expression EOF ;
assignmentsEntry : assignment (COMMA assignment)* EOF ;
fragmentDefEntry : IDENTIFIER (LPAREN (IDENTIFIER (COMMA IDENTIFIER)*)? RPAREN)? EOF ;
fragmentRefEntry : (fragmentExpr | fragmentSpec) EOF ;

assignment : IDENTIFIER ASSIGN expression ;

// ---------- Expressions (precedence: low -> high from bottom to top) ----------
expression
    : primary                                                    # primaryExpr
    | op=(BANG | NOT_W | MINUS) expression                       # unaryExpr
    | expression op=(STAR | SLASH | PERCENT | DIV_W | MOD_W) expression   # binaryExpr
    | expression op=(PLUS | MINUS) expression                    # binaryExpr
    | expression op=(GT | LT | GE | LE | GT_W | LT_W | GE_W | LE_W) expression # binaryExpr
    | expression op=(EQ | NE | EQ_W | NE_W) expression           # binaryExpr
    | expression op=(AND | AND_W) expression                     # binaryExpr
    | expression op=(OR | OR_W) expression                       # binaryExpr
    | expression ELVIS expression                                # elvisExpr
    | <assoc=right> expression QUESTION expression (COLON expression)?   # conditionalExpr
    ;

primary
    : variableExpr
    | selectionExpr
    | messageExpr
    | linkExpr
    | fragmentExpr
    | substitution
    | literal
    | path
    | LPAREN expression RPAREN
    | NO_OP
    ;

// ${user.name}
variableExpr  : VAR_START expression RBRACE ;
// *{name}  (relative to th:object)
selectionExpr : SEL_START expression RBRACE ;
// #{home.welcome(${user.name})}
messageExpr   : MSG_START messageKey (LPAREN expressionList? RPAREN)? RBRACE ;
messageKey    : word (DOT word)* ;
// @{/users/{id}/edit(id=${user.id})}
linkExpr      : LINK_START (urlPart+ | variableExpr) linkParams? RBRACE ;
urlPart       : SLASH | DOT | MINUS | COLON | NUMBER | word | LBRACE IDENTIFIER RBRACE | variableExpr ;
linkParams    : LPAREN linkParam (COMMA linkParam)* RPAREN ;
linkParam     : IDENTIFIER ASSIGN expression ;
// ~{fragments/layout :: header(title='Home')}
fragmentExpr  : FRAG_START fragmentSpec RBRACE ;
fragmentSpec  : templateName (DCOLON fragmentSelector)? ;
templateName  : (word | SLASH | MINUS | DOT)+ ;
fragmentSelector : IDENTIFIER (LPAREN fragmentArgs? RPAREN)? ;
fragmentArgs  : fragmentArg (COMMA fragmentArg)* ;
fragmentArg   : (IDENTIFIER ASSIGN)? expression ;
// |Hello, ${user.name}!|
substitution  : PIPE substPart* SUBST_END ;
substPart     : SUBST_TEXT | variableExpr | selectionExpr ;

// Property navigation / method call inside ${...}: user.address?.city, #lists.size(users)
path          : HASH? (IDENTIFIER | THIS) pathSuffix* ;
pathSuffix
    : (DOT | SAFE_DOT) IDENTIFIER          # propertySuffix
    | LPAREN expressionList? RPAREN        # callSuffix
    | LBRACK expression RBRACK             # indexSuffix
    ;

expressionList : expression (COMMA expression)* ;

literal : STRING | NUMBER | TRUE | FALSE | NULL ;

// keywords may also appear as plain words in URLs / message keys
word : IDENTIFIER | AND_W | OR_W | NOT_W | EQ_W | NE_W | GT_W | LT_W | GE_W | LE_W
     | DIV_W | MOD_W | TRUE | FALSE | NULL | THIS ;
