/*
 * CSSLexer: Lexical rules for CSS (CSS3 subset): selectors, declarations,
 * units, colors, functions (var, calc, rgb), url(), at-rules, !important.
 */
lexer grammar CSSLexer;

COMMENT      : '/*' .*? '*/' -> skip ;
WS           : [ \t\r\n\f]+  -> skip ;   // whitespace between selectors is recovered from token positions

URL          : 'url(' ~[)]* ')' ;
IMPORTANT    : '!' [ \t]* 'important' ;
AT_KEYWORD   : '@' IDENT_BODY ;                   // @media, @import, @keyframes, @font-face
FUNCTION     : IDENT_BODY '(' ;                   // rgb(  var(  calc(  nth-child(
HASH         : '#' [a-zA-Z0-9_\-]+ ;              // #id selector or #fff color
PERCENTAGE   : NUM '%' ;
DIMENSION    : NUM [a-zA-Z]+ ;                    // 10px 1.5em 100vh 2s
NUMBER       : NUM ;
STRING       : '"' ( ~["\\\r\n] | '\\' . )* '"'
             | '\'' ( ~['\\\r\n] | '\\' . )* '\''
             ;
IDENT        : IDENT_BODY ;                       // color, div, --main-color

INCLUDES     : '~=' ;
DASHMATCH    : '|=' ;
PREFIXMATCH  : '^=' ;
SUFFIXMATCH  : '$=' ;
SUBSTRMATCH  : '*=' ;
DCOLON       : '::' ;
COLON        : ':' ;
SEMI         : ';' ;
COMMA        : ',' ;
DOT          : '.' ;
LBRACE       : '{' ;
RBRACE       : '}' ;
LPAREN       : '(' ;
RPAREN       : ')' ;
LBRACK       : '[' ;
RBRACK       : ']' ;
GT           : '>' ;
PLUS         : '+' ;
TILDE        : '~' ;
STAR         : '*' ;
SLASH        : '/' ;
MINUS        : '-' ;
EQUALS       : '=' ;

fragment NUM        : [0-9]+ ('.' [0-9]+)? | '.' [0-9]+ ;
fragment IDENT_BODY : '--' [a-zA-Z0-9_\-]+ | '-'? [a-zA-Z_] [a-zA-Z0-9_\-]* ;
