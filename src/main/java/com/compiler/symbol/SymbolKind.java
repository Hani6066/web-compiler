package com.compiler.symbol;

/** Categories of symbols collected from all four languages. */
public enum SymbolKind {
    // ---- Java / Spring Boot ----
    PACKAGE, IMPORT, CLASS, INTERFACE, FIELD, METHOD, CONSTRUCTOR, PARAMETER, LOCAL_VARIABLE,
    SPRING_COMPONENT,      // @Controller, @Service, @Repository, @Entity ...
    ROUTE,                 // GET /users  -> UserController.list()
    MODEL_ATTRIBUTE,       // model.addAttribute("users", ...)
    VIEW_NAME,             // return "users/list";
    // ---- Thymeleaf / HTML ----
    TEMPLATE,
    TH_ITERATION_VAR,      // th:each="user : ..."
    TH_STATUS_VAR,         // th:each="user, stat : ..."
    TH_LOCAL_VAR,          // th:with="x=..."
    TH_FORM_OBJECT,        // th:object="${user}"
    TH_FRAGMENT,           // th:fragment="header"
    HTML_ID,               // id="main"
    LINK_URL,              // @{/users}
    MESSAGE_KEY,           // #{home.title}
    // ---- CSS ----
    STYLESHEET, CSS_CLASS, CSS_ID, CSS_CUSTOM_PROPERTY, CSS_KEYFRAMES
}
