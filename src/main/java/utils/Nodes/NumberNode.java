package utils.Nodes;

import compiler.ASTNode;

// Leaf nodes
    public class NumberNode extends ASTNode {
        public int value;
        public NumberNode(int value) {this.value = value;}

        @Override
        public String nodeName() {
            return "Integer, " + value;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
