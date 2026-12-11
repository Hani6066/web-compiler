/*
 * CSSParser: Syntax rules for CSS style sheets.
 */
parser grammar CSSParser;

options { tokenVocab = CSSLexer; }

stylesheet : statement* EOF ;

statement
    : ruleSet
    | atRule
    ;

// ---------- Rule set: selector-list { declarations } ----------
ruleSet : selectorList declarationBlock ;

selectorList : selector (COMMA selector)* ;

// combinator is explicit (> + ~); a descendant (space) combinator is
// detected by the AST builder from the gap between token positions
selector : simpleSelector (combinator? simpleSelector)* ;

combinator : GT | PLUS | TILDE ;

simpleSelector
    : IDENT                                         # typeSelector
    | STAR                                          # universalSelector
    | DOT IDENT                                     # classSelector
    | HASH                                          # idSelector
    | LBRACK IDENT (attrOperator (IDENT | STRING))? RBRACK  # attributeSelector
    | COLON IDENT                                   # pseudoClassSelector
    | COLON FUNCTION anyToken* RPAREN               # pseudoFunctionSelector
    | DCOLON IDENT                                  # pseudoElementSelector
    | PERCENTAGE                                    # keyframeSelector
    ;

attrOperator : EQUALS | INCLUDES | DASHMATCH | PREFIXMATCH | SUFFIXMATCH | SUBSTRMATCH ;

declarationBlock : LBRACE declarationList RBRACE ;

declarationList : declaration? (SEMI declaration?)* ;

declaration : IDENT COLON value IMPORTANT? ;

value : term+ ;

term
    : NUMBER | PERCENTAGE | DIMENSION | STRING | IDENT | HASH | URL
    | function
    | COMMA | SLASH | MINUS | PLUS | STAR
    ;

function : FUNCTION value? RPAREN ;

// ---------- At-rules ----------
atRule
    : AT_KEYWORD prelude SEMI                                  # simpleAtRule   // @import url(x);
    | AT_KEYWORD prelude LBRACE statement* RBRACE              # nestedAtRule   // @media (...) { rules }
    | AT_KEYWORD prelude declarationBlock                      # blockAtRule    // @font-face { decls }
    ;

prelude : preludeToken* ;
preludeToken : ~(LBRACE | RBRACE | SEMI) ;

anyToken : ~(RPAREN) ;
