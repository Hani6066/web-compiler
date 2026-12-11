/*
 * HTMLLexer: Lexical rules for HTML documents that contain Thymeleaf
 * attributes (th:text, th:each, th:href, ...). Uses lexer MODES:
 *   DEFAULT  -> text content between tags
 *   TAG_START-> right after '<' or '</' (reads the tag name)
 *   TAG      -> inside a tag (reads attributes)
 *   STYLE / SCRIPT -> raw content of <style> / <script>
 * The value of each th:* attribute is later parsed by ThymeleafParser,
 * and the body of <style> is parsed by CSSParser.
 */
lexer grammar HTMLLexer;

options { caseInsensitive = true; }

// ================= DEFAULT MODE =================
HTML_COMMENT    : '<!--' .*? '-->' ;
DOCTYPE         : '<!' .*? '>' ;
STYLE_OPEN      : '<style' ~[>]* '>'  -> pushMode(STYLE) ;
SCRIPT_OPEN     : '<script' ~[>]* '>' -> pushMode(SCRIPT) ;
CLOSE_TAG_OPEN  : '</' -> pushMode(TAG_START) ;
TAG_OPEN        : '<'  -> pushMode(TAG_START) ;
TEXT            : ~[<]+ ;

// ================= TAG_START MODE =================
mode TAG_START;
TS_WS     : [ \t\r\n]+ -> skip ;
// Void elements never have a closing tag
VOID_NAME : ( 'area' | 'base' | 'br' | 'col' | 'embed' | 'hr' | 'img'
            | 'input' | 'link' | 'meta' | 'source' | 'track' | 'wbr' ) -> mode(TAG) ;
TAG_NAME  : NAME -> mode(TAG) ;

// ================= TAG MODE =================
mode TAG;
TAG_WS          : [ \t\r\n]+ -> skip ;
TAG_SLASH_CLOSE : '/>' -> popMode ;
TAG_CLOSE       : '>'  -> popMode ;
EQUALS          : '=' ;
ATTR_VALUE      : '"' ~["]* '"'
                | '\'' ~[']* '\''
                ;
ATTR_NAME       : [a-z_:@] [a-z0-9_:.\-]* ;      // e.g. class, th:each, data-th-text
UNQUOTED_VALUE  : ~[ \t\r\n"'=<>`/]+ ;

// ================= STYLE / SCRIPT =================
mode STYLE;
STYLE_BODY  : .*? '</style>'  -> popMode ;

mode SCRIPT;
SCRIPT_BODY : .*? '</script>' -> popMode ;

fragment NAME : [a-z] [a-z0-9\-]* ;
