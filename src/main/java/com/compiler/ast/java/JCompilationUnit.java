package com.compiler.ast.java;

import com.compiler.ast.ASTNode;
import java.util.List;

/** Root of a Java file: package + imports + classes. */
public class JCompilationUnit extends JNode {
    public final String fileName;
    public final String packageName;
    public final List<JImport> imports;
    public final List<JClassDecl> types;

    public JCompilationUnit(int line, String fileName, String packageName,
                            List<JImport> imports, List<JClassDecl> types) {
        super(line);
        this.fileName = fileName;
        this.packageName = packageName;
        this.imports = imports;
        this.types = types;
    }

    @Override public String getLabel() {
        return "JavaFile '" + fileName + "' package=" + packageName;
    }
    @Override public List<ASTNode> getChildren() { return children(imports, types); }
}
