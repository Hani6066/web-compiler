/*
 * HTMLParser: Syntax rules for HTML + Thymeleaf templates.
 */
parser grammar HTMLParser;

options { tokenVocab = HTMLLexer; }

htmlDocument : node* EOF ;

node
    : element
    | styleElement
    | scriptElement
    | HTML_COMMENT
    | DOCTYPE
    | TEXT
    ;

element
    : TAG_OPEN VOID_NAME attribute* (TAG_CLOSE | TAG_SLASH_CLOSE)          # voidElement
    | TAG_OPEN TAG_NAME attribute* TAG_SLASH_CLOSE                          # selfClosingElement
    | TAG_OPEN TAG_NAME attribute* TAG_CLOSE
          node*
      CLOSE_TAG_OPEN tagName TAG_CLOSE                                      # normalElement
    ;

tagName : TAG_NAME | VOID_NAME ;

attribute : ATTR_NAME (EQUALS attrValue)? ;

attrValue : ATTR_VALUE | UNQUOTED_VALUE | ATTR_NAME ;

styleElement  : STYLE_OPEN STYLE_BODY ;
scriptElement : SCRIPT_OPEN SCRIPT_BODY ;
