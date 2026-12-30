package compiler;

import java.util.ArrayList;
import java.util.List;

public abstract class ASTNode {
    
    public abstract String nodeName();
    public abstract void accept(compiler.Semantics.SemanticAnalyzer visitor);

    public List<ASTNode> children() {
        return new ArrayList<>();
    }

    @Override
    public String toString() {
        return nodeName();
    }
}