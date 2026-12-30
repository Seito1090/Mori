package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class ArrayCreateNode extends ASTNode {
        public String type;
        public ASTNode size;
        public ArrayCreateNode(String type, ASTNode size){this.type = type; this.size = size;}

        @Override
        public String nodeName() {
            return "ArrayCreation, " + type;
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (size != null) out.add(size);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
