package com.compiler.ast.thymeleaf;

import com.compiler.ast.ASTNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @{/users/{id}(id=${user.id})} : URL expression. */
public class TLinkExpr extends TNode {
    public final String url;
    public final List<TNode> urlExpressions;          // ${...} used inside the URL itself
    public final Map<String, TNode> params = new LinkedHashMap<>();

    public TLinkExpr(int line, String url, List<TNode> urlExpressions) {
        super(line);
        this.url = url;
        this.urlExpressions = urlExpressions;
    }

    @Override public String getLabel() {
        return "LinkExpr @{" + url + "}" + (params.isEmpty() ? "" : " params=" + params.keySet());
    }
    @Override public List<ASTNode> getChildren() {
        List<Object> all = new ArrayList<>(urlExpressions);
        all.addAll(params.values());
        return children(all);
    }
}
