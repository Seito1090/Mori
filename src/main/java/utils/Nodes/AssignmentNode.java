package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class AssignmentNode extends ASTNode {
        public ASTNode target, value;
        public AssignmentNode(ASTNode target, ASTNode value){this.target = target; this.value = value;}

        @Override
        public String nodeName() {
            return "AssignmentOperator";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (target != null) out.add(target);
            if (value != null) out.add(value);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
