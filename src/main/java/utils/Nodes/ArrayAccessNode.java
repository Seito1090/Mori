package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class ArrayAccessNode extends ASTNode {
        public ASTNode arrayId, arrayElement;
        public ArrayAccessNode(ASTNode arrayId, ASTNode arrayElement){this.arrayId = arrayId; this.arrayElement = arrayElement;}

        @Override
        public String nodeName() {
            return "ArrayAccess";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (arrayId != null) out.add(arrayId);
            if (arrayElement != null) out.add(arrayElement);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
