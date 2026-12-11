package com.compiler.semantic;

import java.util.*;

/**
 * Information gathered while building the symbol table that is needed
 * by the cross-language checks (Java <-> Thymeleaf <-> CSS).
 */
public class ProjectContext {

    /** A reference to something from a source location. */
    public record Ref(String name, String file, int line) { }

    /** view name -> model attributes added by the controller method that returns it */
    public final Map<String, Set<String>> viewModel = new LinkedHashMap<>();
    /** view name -> where it was returned (for error messages) */
    public final Map<String, Ref> viewSources = new LinkedHashMap<>();
    /** route patterns, e.g. "GET /users/{id}" */
    public final Set<String> routes = new LinkedHashSet<>();
    /** "redirect:/users" targets */
    public final List<Ref> redirects = new ArrayList<>();

    /** template name (users/list) -> file */
    public final Map<String, String> templates = new LinkedHashMap<>();
    /** template name -> fragments defined in it */
    public final Map<String, Set<String>> fragments = new LinkedHashMap<>();
    public final List<Ref> fragmentRefs = new ArrayList<>();   // name = "template :: selector"
    public final List<Ref> linkRefs = new ArrayList<>();
    public final List<Ref> htmlClassRefs = new ArrayList<>();
    public final Set<String> usedModelVariables = new HashSet<>();

    public final List<Ref> cssVarRefs = new ArrayList<>();
}
