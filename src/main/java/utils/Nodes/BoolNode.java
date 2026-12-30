package utils.Nodes;

import compiler.ASTNode;

public class BoolNode extends ASTNode {
        public boolean value;
        public BoolNode(boolean value) {this.value = value;}

        @Override
        public String nodeName() {
            return "Boolean, " + value;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
