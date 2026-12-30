package utils.Nodes;

import compiler.ASTNode;

public class FloatNode extends ASTNode {
        public float value;
        public FloatNode(float value) {this.value = value;}

        @Override
        public String nodeName() {
            return "Float, " + value;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
