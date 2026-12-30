package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class UnaryNode extends ASTNode {
        public ASTNode child;
        public UnaryNode(ASTNode child){this.child = child;}

        @Override
        public String nodeName() {
            return "UnaryOperator";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (child != null) out.add(child);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
