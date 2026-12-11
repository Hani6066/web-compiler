/*
 * ThymeleafLexer: Lexical rules for Thymeleaf Standard Expressions,
 * i.e. the values written inside th:* attributes and [[...]] inlining:
 *    ${...}  variable expression        *{...}  selection expression
 *    #{...}  message (i18n) expression  @{...}  link (URL) expression
 *    ~{...}  fragment expression        |...|   literal substitution
 * Every '{' pushes DEFAULT_MODE and every '}' pops it, so braces stay
 * balanced even inside |Hello ${name}| substitutions.
 */
lexer grammar ThymeleafLexer;

// ---------- Expression openers ----------
VAR_START  : '${' -> pushMode(DEFAULT_MODE) ;
SEL_START  : '*{' -> pushMode(DEFAULT_MODE) ;
MSG_START  : '#{' -> pushMode(DEFAULT_MODE) ;
LINK_START : '@{' -> pushMode(DEFAULT_MODE) ;
FRAG_START : '~{' -> pushMode(DEFAULT_MODE) ;
LBRACE     : '{'  -> pushMode(DEFAULT_MODE) ;
RBRACE     : '}'  -> popMode ;
PIPE       : '|'  -> pushMode(SUBST) ;

// ---------- Textual operators ----------
AND_W : 'and' ;  OR_W : 'or' ;  NOT_W : 'not' ;
EQ_W  : 'eq' ;   NE_W : 'ne' ;  GT_W  : 'gt' ;  LT_W : 'lt' ;
GE_W  : 'ge' ;   LE_W : 'le' ;  DIV_W : 'div' ; MOD_W : 'mod' ;
TRUE  : 'true' ; FALSE : 'false' ; NULL : 'null' ; THIS : 'this' ;

// ---------- Symbols / operators ----------
DCOLON   : '::' ;
ELVIS    : '?:' ;
SAFE_DOT : '?.' ;
EQ       : '==' ;
NE       : '!=' ;
GE       : '>=' ;
LE       : '<=' ;
GT       : '>' ;
LT       : '<' ;
ASSIGN   : '=' ;
AND      : '&&' ;
OR       : '||' ;
BANG     : '!' ;
QUESTION : '?' ;
COLON    : ':' ;
PLUS     : '+' ;
MINUS    : '-' ;
STAR     : '*' ;
SLASH    : '/' ;
PERCENT  : '%' ;
DOT      : '.' ;
COMMA    : ',' ;
LPAREN   : '(' ;
RPAREN   : ')' ;
LBRACK   : '[' ;
RBRACK   : ']' ;
HASH     : '#' ;        // utility objects: #lists, #strings, #temporals ...
NO_OP    : '_' ;

// ---------- Literals ----------
STRING     : '\'' ( ~['\\] | '\\' . )* '\'' ;
NUMBER     : [0-9]+ ('.' [0-9]+)? ;
IDENTIFIER : [a-zA-Z$] [a-zA-Z0-9_$]* | '_' [a-zA-Z0-9_$]+ ;

WS : [ \t\r\n]+ -> skip ;

// ---------- Literal substitution |text ${expr} text| ----------
mode SUBST;
SUBST_END       : '|'  -> popMode ;
SUBST_VAR_START : '${' -> type(VAR_START), pushMode(DEFAULT_MODE) ;
SUBST_SEL_START : '*{' -> type(SEL_START), pushMode(DEFAULT_MODE) ;
SUBST_TEXT      : ( ~[|$*] | '$' ~[{|] | '*' ~[{|] )+ ;
