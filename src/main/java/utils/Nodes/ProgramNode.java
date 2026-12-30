package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class ProgramNode extends ASTNode {
        public ASTNode root;
        public ProgramNode(ASTNode root){this.root = root;}

        @Override
        public String nodeName() {
            return "Program";
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (root != null) out.add(root);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
