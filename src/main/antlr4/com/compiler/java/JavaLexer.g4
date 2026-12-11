/*
 * JavaLexer: Lexical rules for the subset of Java used in Spring Boot
 * applications (controllers, services, entities, repositories).
 */
lexer grammar JavaLexer;


PACKAGE      : 'package';
IMPORT       : 'import';
CLASS        : 'class';
INTERFACE    : 'interface';
ENUM         : 'enum';
EXTENDS      : 'extends';
IMPLEMENTS   : 'implements';
PUBLIC       : 'public';
PRIVATE      : 'private';
PROTECTED    : 'protected';
STATIC       : 'static';
FINAL        : 'final';
ABSTRACT     : 'abstract';
VOID         : 'void';
RETURN       : 'return';
IF           : 'if';
ELSE         : 'else';
FOR          : 'for';
WHILE        : 'while';
BREAK        : 'break';
CONTINUE     : 'continue';
NEW          : 'new';
THIS         : 'this';
SUPER        : 'super';
THROW        : 'throw';
THROWS       : 'throws';
TRY          : 'try';
CATCH        : 'catch';
FINALLY      : 'finally';
INSTANCEOF   : 'instanceof';
NULL         : 'null';
TRUE         : 'true';
FALSE        : 'false';


INT_T     : 'int';
LONG_T    : 'long';
DOUBLE_T  : 'double';
FLOAT_T   : 'float';
BOOLEAN_T : 'boolean';
CHAR_T    : 'char';
BYTE_T    : 'byte';
SHORT_T   : 'short';


FLOAT_LITERAL  : DIGIT+ '.' DIGIT+ [fFdD]? ;
INT_LITERAL    : DIGIT+ [lL]? ;
STRING_LITERAL : '"' ( ~["\\\r\n] | ESC )* '"' ;
CHAR_LITERAL   : '\'' ( ~['\\\r\n] | ESC ) '\'' ;

// ---------- Separators ----------
LPAREN    : '(';
RPAREN    : ')';
LBRACE    : '{';
RBRACE    : '}';
LBRACK    : '[';
RBRACK    : ']';
SEMI      : ';';
COMMA     : ',';
COLONCOLON: '::';
DOT       : '.';
AT        : '@';
ARROW     : '->';
ELLIPSIS  : '...';

// ---------- Operators ----------
ASSIGN     : '=';
ADD_ASSIGN : '+=';
SUB_ASSIGN : '-=';
EQ         : '==';
NE         : '!=';
LE         : '<=';
GE         : '>=';
LT         : '<';
GT         : '>';   // no '>>' token, so nested generics like List<List<T>> work
AND        : '&&';
OR         : '||';
BITOR      : '|';   // multi-catch: catch (A | B e)
INC        : '++';
DEC        : '--';
PLUS       : '+';
MINUS      : '-';
STAR       : '*';
DIV        : '/';
MOD        : '%';
BANG       : '!';
QUESTION   : '?';
COLON      : ':';


IDENTIFIER : LETTER (LETTER | DIGIT)* ;


WS            : [ \t\r\n\f]+    -> skip;
LINE_COMMENT  : '//' ~[\r\n]*   -> skip;
BLOCK_COMMENT : '/*' .*? '*/'   -> skip;

fragment DIGIT  : [0-9];
fragment LETTER : [a-zA-Z_$];
fragment ESC    : '\\' [btnfr"'\\u0-9];
